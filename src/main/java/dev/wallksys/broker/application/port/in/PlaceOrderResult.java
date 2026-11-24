package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.Order;

public record PlaceOrderResult(Order order, boolean replayed) {
}
