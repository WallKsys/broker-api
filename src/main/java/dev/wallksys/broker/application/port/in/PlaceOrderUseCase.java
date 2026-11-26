package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.Order;
import dev.wallksys.broker.domain.model.OrderRequest;
import dev.wallksys.broker.domain.model.UserId;

public interface PlaceOrderUseCase {

    PlaceOrderResult place(PlaceOrderCommand command);

    record PlaceOrderCommand(UserId userId, String idempotencyKey, OrderRequest request) {
    }

    record PlaceOrderResult(Order order, boolean replayed) {
    }
}
