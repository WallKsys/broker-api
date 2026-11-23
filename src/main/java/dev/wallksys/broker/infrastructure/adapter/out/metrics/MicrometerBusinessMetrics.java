package dev.wallksys.broker.infrastructure.adapter.out.metrics;

import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.OrderStatus;
import dev.wallksys.broker.domain.model.OrderType;
import dev.wallksys.broker.domain.model.RejectionReason;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

import java.time.Duration;

public class MicrometerBusinessMetrics implements BusinessMetrics {

    private final MeterRegistry registry;

    public MicrometerBusinessMetrics(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void orderProcessed(OrderSide side, OrderType type, OrderStatus status,
            RejectionReason rejectionReasonOrNull) {
        String rejectionReason = rejectionReasonOrNull == null ? "NONE" : rejectionReasonOrNull.name();
        counter("broker.orders.processed", "side", side.name(), "type", type.name(), "status", status.name(),
                "rejection_reason", rejectionReason).increment();
    }

    @Override
    public void orderCancelled(boolean alreadyCancelled) {
        counter("broker.orders.cancelled", "already_cancelled", Boolean.toString(alreadyCancelled)).increment();
    }

    @Override
    public void idempotentReplay(OrderSide side) {
        counter("broker.idempotency.replays", "side", side.name()).increment();
    }

    @Override
    public void idempotencyConflict() {
        counter("broker.idempotency.conflicts").increment();
    }

    @Override
    public void accountLockWaited(Duration waitTime) {
        Timer.builder("broker.account.lock.wait").publishPercentileHistogram().register(registry).record(waitTime);
    }

    private Counter counter(String name, String... tags) {
        return registry.counter(name, tags);
    }
}
