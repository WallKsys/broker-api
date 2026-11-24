package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.OrderRequest;
import dev.wallksys.broker.domain.model.UserId;

public record PlaceOrderCommand(UserId userId, String idempotencyKey, OrderRequest request) {
}
