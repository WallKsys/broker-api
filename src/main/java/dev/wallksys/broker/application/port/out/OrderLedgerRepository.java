package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.CashMovement;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.Money;
import dev.wallksys.broker.domain.model.Order;
import dev.wallksys.broker.domain.model.OrderHistoryCriteria;
import dev.wallksys.broker.domain.model.OrderRecord;
import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.OrderStatus;
import dev.wallksys.broker.domain.model.OrderType;
import dev.wallksys.broker.domain.model.Rejection;
import dev.wallksys.broker.domain.model.RequestFingerprint;
import dev.wallksys.broker.domain.model.UserId;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Rows of the orders table: orders, cash movements and their records (Constitution I). */
public interface OrderLedgerRepository {

    Optional<IdempotencyRecord> findIdempotencyRecord(UserId userId, String key);

    Order findById(long id);

    Order save(NewOrder order);

    CashMovement findCashMovement(long id);

    CashMovement save(NewCashMovement movement);

    Optional<OrderRecord> findRecord(UserId userId, long orderId);

    Optional<OrderRecord> findRecordById(long orderId);

    boolean cancelIfNew(UserId userId, long orderId);

    List<OrderRecord> history(UserId userId, OrderHistoryCriteria criteria, int maxResults);

    record IdempotencyRecord(long orderId, OrderSide side, RequestFingerprint fingerprint) {
    }

    record NewOrder(
            UserId userId, InstrumentId instrumentId, String ticker, OrderSide side, OrderType type,
            OrderStatus status, long quantity, Money price, Money requestedAmount, Rejection rejection,
            Instant createdAt, String idempotencyKey, RequestFingerprint fingerprint) {
    }

    record NewCashMovement(UserId userId, InstrumentId instrumentId, OrderSide side, OrderStatus status,
            Money amount, Rejection rejection, Instant createdAt, String idempotencyKey,
            RequestFingerprint fingerprint) {
    }
}
