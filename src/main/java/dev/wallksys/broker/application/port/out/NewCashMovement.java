package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.Money;
import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.OrderStatus;
import dev.wallksys.broker.domain.model.Rejection;
import dev.wallksys.broker.domain.model.RequestFingerprint;
import dev.wallksys.broker.domain.model.UserId;

import java.time.Instant;

public record NewCashMovement(UserId userId, InstrumentId instrumentId, OrderSide side, OrderStatus status,
        Money amount, Rejection rejection, Instant createdAt, String idempotencyKey, RequestFingerprint fingerprint) {
}
