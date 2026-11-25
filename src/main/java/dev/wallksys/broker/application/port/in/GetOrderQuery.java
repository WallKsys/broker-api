package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.OrderRecord;
import dev.wallksys.broker.domain.model.UserId;

public interface GetOrderQuery {

    OrderRecord get(UserId userId, long orderId);
}
