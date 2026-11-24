package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.CashMovement;

public record CashMovementResult(CashMovement movement, boolean replayed) {
}
