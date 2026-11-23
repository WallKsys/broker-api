package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.Order;
import dev.wallksys.broker.domain.model.UserId;

import java.util.Optional;

public interface OrderRepository {

    Optional<IdempotencyRecord> findIdempotencyRecord(UserId userId, String key);

    Order findById(long id);

    Order save(NewOrder order);
}
