package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.Instrument;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.InstrumentSearchCriteria;
import dev.wallksys.broker.domain.model.InstrumentSummary;

import java.util.List;
import java.util.Optional;

/** The instruments table: lookup, the ARS cash instrument and the ranked search (spec 004). */
public interface InstrumentRepository {

    Optional<Instrument> findById(InstrumentId instrumentId);

    Optional<InstrumentId> findCashInstrument();

    List<RankedInstrument> search(InstrumentSearchCriteria criteria, int maxResults);

    record RankedInstrument(int rank, InstrumentSummary instrument) {
    }
}
