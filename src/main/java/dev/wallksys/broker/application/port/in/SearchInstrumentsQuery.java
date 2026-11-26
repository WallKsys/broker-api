package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.CursorPage;
import dev.wallksys.broker.domain.model.InstrumentSearchCriteria;
import dev.wallksys.broker.domain.model.InstrumentSummary;
import dev.wallksys.broker.domain.model.SearchCursor;

public interface SearchInstrumentsQuery {
    CursorPage<InstrumentSummary, SearchCursor> search(InstrumentSearchCriteria criteria);
}
