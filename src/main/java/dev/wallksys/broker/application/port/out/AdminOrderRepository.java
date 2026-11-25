package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.UserId;

import java.util.Optional;

public interface AdminOrderRepository {

    Optional<UserId> findOwner(long orderId);

    boolean delete(long orderId);

    boolean executeIfNew(long orderId);
}
