package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.CashMovement;
import dev.wallksys.broker.domain.model.InstrumentId;

import java.util.Optional;

public interface CashMovementRepository {

    CashMovement findById(long id);

    CashMovement save(NewCashMovement movement);

    Optional<InstrumentId> findCashInstrument();
}
