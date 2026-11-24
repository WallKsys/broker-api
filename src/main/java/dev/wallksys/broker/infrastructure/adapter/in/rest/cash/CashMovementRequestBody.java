package dev.wallksys.broker.infrastructure.adapter.in.rest.cash;

import dev.wallksys.broker.infrastructure.adapter.in.rest.format.DecimalString;
import jakarta.validation.constraints.NotNull;

public record CashMovementRequestBody(@NotNull @DecimalString String amount) {
}
