package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.CursorPage;
import dev.wallksys.broker.domain.model.HistoryCursor;
import dev.wallksys.broker.domain.model.OrderHistoryCriteria;
import dev.wallksys.broker.domain.model.OrderRecord;
import dev.wallksys.broker.domain.model.UserId;

public interface OrderQuery {

    OrderRecord get(UserId userId, long orderId);

    CursorPage<OrderRecord, HistoryCursor> list(UserId userId, OrderHistoryCriteria criteria);
}
