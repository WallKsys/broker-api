package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.CashMovement;

public interface CashMovementRepository {

    CashMovement findById(long id);

    CashMovement save(NewCashMovement movement);
}
