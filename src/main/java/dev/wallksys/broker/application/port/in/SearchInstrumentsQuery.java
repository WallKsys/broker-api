package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.InstrumentPage;
import dev.wallksys.broker.domain.model.InstrumentSearchCriteria;

public interface SearchInstrumentsQuery {
    InstrumentPage search(InstrumentSearchCriteria criteria);
}
