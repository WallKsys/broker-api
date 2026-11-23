package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.Instrument;
import dev.wallksys.broker.domain.model.InstrumentId;

import java.util.Optional;

public interface InstrumentRepository {

    Optional<Instrument> findById(InstrumentId instrumentId);
}
