package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.OrderRecord;

public interface ExecuteOrderUseCase {

    OrderRecord execute(long orderId);
}
