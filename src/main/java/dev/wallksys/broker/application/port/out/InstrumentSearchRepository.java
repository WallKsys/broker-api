package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.InstrumentSearchCriteria;
import dev.wallksys.broker.domain.model.RankedInstrument;

import java.util.List;

public interface InstrumentSearchRepository {
    List<RankedInstrument> search(InstrumentSearchCriteria criteria, int maxResults);
}
