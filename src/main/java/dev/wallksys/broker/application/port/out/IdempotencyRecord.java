package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.RequestFingerprint;

public record IdempotencyRecord(long orderId, OrderSide side, RequestFingerprint fingerprint) {
}
