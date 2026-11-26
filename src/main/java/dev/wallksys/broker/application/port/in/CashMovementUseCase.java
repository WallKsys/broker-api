package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.CashMovement;
import dev.wallksys.broker.domain.model.CashMovementRequest;
import dev.wallksys.broker.domain.model.UserId;

public interface CashMovementUseCase {

    CashMovementResult deposit(CashMovementCommand command);

    CashMovementResult withdraw(CashMovementCommand command);

    record CashMovementCommand(UserId userId, String idempotencyKey, CashMovementRequest request) {
    }

    record CashMovementResult(CashMovement movement, boolean replayed) {
    }
}
