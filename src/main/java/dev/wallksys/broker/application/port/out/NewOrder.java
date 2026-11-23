package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.Money;
import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.OrderStatus;
import dev.wallksys.broker.domain.model.OrderType;
import dev.wallksys.broker.domain.model.Rejection;
import dev.wallksys.broker.domain.model.RequestFingerprint;
import dev.wallksys.broker.domain.model.UserId;

import java.time.Instant;

public record NewOrder(
        UserId userId, InstrumentId instrumentId, String ticker, OrderSide side, OrderType type,
        OrderStatus status, long quantity, Money price, Money requestedAmount, Rejection rejection,
        Instant createdAt, String idempotencyKey, RequestFingerprint fingerprint) {
}
