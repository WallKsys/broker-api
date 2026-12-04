#!/usr/bin/env bash
# Checks the size of a pull request against the 400-line limit (Constitution Principle X, TEC-30).
#
# Usage:
#   scripts/check-pr-size.sh [BASE_REF] [--body-file FILE]
#
#   BASE_REF     Branch the PR targets. Default: origin/main if it exists, otherwise main.
#   --body-file  File with the PR description. When the size exceeds the limit, the check passes only
#                if the description contains a non-empty "## Size justification" section.
#
# Counted: added + deleted lines of every changed file, except the exclusions below. Binary files count 0, but a
# file git reports as binary whose extension is not a known binary type fails the check.
# The PR cannot change how it is counted: git attributes are read from the merge base (git >= 2.41; with an
# older git, a PR that touches a .gitattributes file fails).
# Exit codes: 0 = within limit, or over limit with justification; 1 = over limit without justification, or the
#             PR cannot be measured; 2 = usage error.
set -euo pipefail

LIMIT=400
KNOWN_BINARY=" png jpg jpeg gif webp ico pdf zip gz jar woff woff2 ttf otf "
BASE_REF=""
BODY_FILE=""

while [[ $# -gt 0 ]]; do
  case "$1" in
    --body-file) BODY_FILE="${2:-}"; shift 2 ;;
    -h|--help) sed -n '2,17p' "$0"; exit 0 ;;
    *) BASE_REF="$1"; shift ;;
  esac
done

if [[ -z "$BASE_REF" ]]; then
  if git rev-parse --verify --quiet origin/main >/dev/null; then BASE_REF="origin/main"; else BASE_REF="main"; fi
fi
if ! git rev-parse --verify --quiet "$BASE_REF" >/dev/null; then
  echo "ERROR: base ref '$BASE_REF' not found." >&2
  exit 2
fi

# Paths that are not reviewed line by line (TEC-30):
#  - tool-generated or vendored files: Maven Wrapper, Spec Kit, OpenCode
#  - V1 migration: verbatim copy of the database.sql provided with the problem statement
#  - published OpenAPI contract: verbatim copy of the latest specs/NNN-*/contracts/openapi.yaml
#  - observability/: verbatim copy of specs/010-observability/observability/ (dashboards, provisioning)
#  - spec artifacts written before implementation: specs/, Gherkin features, docs, Markdown
EXCLUDES=(
  ':(exclude)mvnw'
  ':(exclude)mvnw.cmd'
  ':(exclude).mvn/**'
  ':(exclude).specify/**'
  ':(exclude).opencode/**'
  ':(exclude)specs/**'
  ':(exclude)docs/**'
  ':(exclude)src/test/resources/features/**'
  ':(exclude)src/main/resources/db/migration/V1__*'
  ':(exclude)src/main/resources/static/openapi/openapi.yaml'
  ':(exclude)observability/**'
  ':(exclude)*.md'
)

cd "$(git rev-parse --show-toplevel)"
MERGE_BASE=$(git merge-base "$BASE_REF" HEAD)

# A .gitattributes of the PR could mark its files as binary or "-diff" and make them count 0. Read the
# attributes from the merge base instead. git older than 2.41 silently ignores GIT_ATTR_SOURCE: fail closed.
ALL_PATHS=$(git -c core.quotePath=false diff --no-renames --name-only "$MERGE_BASE" HEAD)
if grep -q -E '(^|/)\.gitattributes"?$' <<<"$ALL_PATHS"; then
  GIT_VERSION=$(git version | sed -n -E 's/^git version ([0-9]+)\.([0-9]+).*/\1 \2/p')
  read -r GIT_MAJOR GIT_MINOR <<<"${GIT_VERSION:-0 0}"
  if (( GIT_MAJOR < 2 || (GIT_MAJOR == 2 && GIT_MINOR < 41) )); then
    echo "FAILED: this PR touches a .gitattributes file and measuring it safely needs git 2.41 or newer."
    exit 1
  fi
fi
export GIT_ATTR_SOURCE="$MERGE_BASE"

# The diff goes to a file so that its exit status is checked: a failed diff must not measure 0.
# No EXIT trap: in bash 3.2 it can turn the status of an aborted script into 0.
NUMSTAT=$(mktemp)
if ! git diff -M --numstat -z "$MERGE_BASE" HEAD -- . "${EXCLUDES[@]}" >"$NUMSTAT"; then
  rm -f "$NUMSTAT"
  echo "ERROR: could not measure the pull request: git diff failed." >&2
  exit 1
fi

TOTAL=0
DETAIL=""
UNKNOWN_BINARY=()
# -z: paths come unquoted; a rename is "added<TAB>deleted<TAB>" followed by the old and the new path.
# Each record is read whole and split on its first two tabs: a tab is IFS whitespace, so "read" with IFS set to a
# tab would trim it from a path (a file named with only a tab would look like a rename and hide the next records).
while IFS= read -r -d '' record; do
  added=${record%%$'\t'*}
  rest=${record#*$'\t'}
  deleted=${rest%%$'\t'*}
  path=${rest#*$'\t'}
  if [[ -z "$path" ]]; then
    IFS= read -r -d '' _
    IFS= read -r -d '' path
  fi
  shown="${path//[[:cntrl:]]/?}"
  # Binary files are reported as "-": they count as 0 lines, and only the known binary types may go unmeasured.
  if [[ "$added" == "-" ]]; then
    extension=""
    name="${path##*/}"
    [[ "$name" == *.* ]] && extension=$(printf '%s' "${name##*.}" | tr '[:upper:]' '[:lower:]')
    if [[ -z "$extension" || "$extension" == *" "* || "$KNOWN_BINARY" != *" $extension "* ]]; then
      UNKNOWN_BINARY+=("$shown")
    fi
    added=0
    deleted=0
  fi
  lines=$((added + deleted))
  TOTAL=$((TOTAL + lines))
  DETAIL+=$(printf '%6d  %s' "$lines" "$shown")$'\n'
done <"$NUMSTAT"
rm -f "$NUMSTAT"

echo "PR size check (limit: $LIMIT lines, base: $BASE_REF)"
echo "--------------------------------------------------------"
printf '%s' "$DETAIL"
echo "--------------------------------------------------------"
echo "Total counted lines: $TOTAL"

# A size justification does not waive this: a file that cannot be measured is not a size question.
if (( ${#UNKNOWN_BINARY[@]} > 0 )); then
  echo "FAILED: binary files that cannot be measured (not a known binary type):"
  printf '  %s\n' "${UNKNOWN_BINARY[@]}"
  echo "A source file must not contain NUL bytes. A new binary type is added to KNOWN_BINARY on main first."
  exit 1
fi

if (( TOTAL <= LIMIT )); then
  echo "OK: within the limit."
  exit 0
fi

echo "Over the limit by $((TOTAL - LIMIT)) lines."

if [[ -n "$BODY_FILE" && -f "$BODY_FILE" ]]; then
  # Text of the "## Size justification" section: from its heading to the next "## " heading,
  # ignoring HTML comments (including multi-line ones), blank lines and placeholders such as "N/A".
  JUSTIFICATION=$(awk '
    /^## Size justification/ { inside=1; next }
    inside && /^## / { inside=0 }
    inside { print }
  ' "$BODY_FILE" | perl -0777 -pe 's/<!--.*?-->//gs' | grep -v -E '^[[:space:]]*$' | grep -v -i -E '^[[:space:]]*(n/?a|none|-)[[:space:]]*$' || true)
  if [[ -n "$JUSTIFICATION" ]]; then
    echo "ACCEPTED FOR REVIEW: the PR includes a size justification. The reviewer decides whether it is valid."
    exit 0
  fi
fi

echo "FAILED: split the change into smaller PRs with a logical separation, or add a"
echo "'## Size justification' section to the PR description explaining why it cannot be smaller."
exit 1
