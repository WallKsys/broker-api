package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.OrderHistoryCriteria;
import dev.wallksys.broker.domain.model.OrderHistoryPage;
import dev.wallksys.broker.domain.model.UserId;

public interface GetOrderHistoryQuery {

    OrderHistoryPage list(UserId userId, OrderHistoryCriteria criteria);
}
