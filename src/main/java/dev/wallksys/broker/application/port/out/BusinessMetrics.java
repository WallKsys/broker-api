package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.OrderStatus;
import dev.wallksys.broker.domain.model.OrderType;
import dev.wallksys.broker.domain.model.RejectionReason;

import java.time.Duration;

public interface BusinessMetrics {

    void orderProcessed(OrderSide side, OrderType type, OrderStatus status, RejectionReason rejectionReasonOrNull);

    void orderCancelled(boolean alreadyCancelled);

    void idempotentReplay(OrderSide side);

    void idempotencyConflict();

    void accountLockWaited(Duration waitTime);
}
