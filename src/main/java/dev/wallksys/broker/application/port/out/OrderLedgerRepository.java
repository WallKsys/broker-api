package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.OrderHistoryCriteria;
import dev.wallksys.broker.domain.model.OrderRecord;
import dev.wallksys.broker.domain.model.UserId;

import java.util.List;
import java.util.Optional;

public interface OrderLedgerRepository {

    Optional<OrderRecord> findRecord(UserId userId, long orderId);

    Optional<OrderRecord> findRecordById(long orderId);

    boolean cancelIfNew(UserId userId, long orderId);

    List<OrderRecord> history(UserId userId, OrderHistoryCriteria criteria, int maxResults);
}
