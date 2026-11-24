package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.CashMovementRequest;
import dev.wallksys.broker.domain.model.UserId;

public record CashMovementCommand(UserId userId, String idempotencyKey, CashMovementRequest request) {
}
