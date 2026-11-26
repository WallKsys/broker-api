package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.PlaceOrderCommand;
import dev.wallksys.broker.application.port.in.PlaceOrderResult;
import dev.wallksys.broker.application.port.in.PlaceOrderUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository.NewOrder;
import dev.wallksys.broker.domain.exception.InvalidRequestException;
import dev.wallksys.broker.domain.exception.NotFoundException;
import dev.wallksys.broker.domain.model.Account;
import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.domain.model.Instrument;
import dev.wallksys.broker.domain.model.InstrumentType;
import dev.wallksys.broker.domain.model.MarketQuote;
import dev.wallksys.broker.domain.model.Order;
import dev.wallksys.broker.domain.model.OrderRequest;
import dev.wallksys.broker.domain.model.Rejection;
import dev.wallksys.broker.domain.model.RequestFingerprint;
import dev.wallksys.broker.domain.model.ShareBalance;
import dev.wallksys.broker.domain.model.UserId;
import dev.wallksys.broker.domain.service.OrderEvaluator;
import dev.wallksys.broker.domain.service.OrderEvaluator.OrderEvaluation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.OptionalLong;

public class PlaceOrderService implements PlaceOrderUseCase {

    private final AccountRepository accountLock;
    private final OrderLedgerRepository orders;
    private final IdempotencyLookup idempotencyLookup;
    private final InstrumentRepository instruments;
    private final MarketDataRepository marketData;
    private final LedgerReader ledger;
    private final OrderEvaluator evaluator;
    private final BusinessMetrics metrics;
    private final Clock clock;

    public PlaceOrderService(AccountRepository accountLock, OrderLedgerRepository orders, InstrumentRepository instruments,
            MarketDataRepository marketData, LedgerReader ledger, OrderEvaluator evaluator,
            BusinessMetrics metrics, Clock clock) {
        this(accountLock, orders, instruments, marketData, ledger, evaluator, metrics, clock,
                new IdempotencyLookup(orders, metrics));
    }

    public PlaceOrderService(AccountRepository accountLock, OrderLedgerRepository orders, InstrumentRepository instruments,
            MarketDataRepository marketData, LedgerReader ledger, OrderEvaluator evaluator,
            BusinessMetrics metrics, Clock clock, IdempotencyLookup idempotencyLookup) {
        this.accountLock = accountLock;
        this.orders = orders;
        this.idempotencyLookup = idempotencyLookup;
        this.instruments = instruments;
        this.marketData = marketData;
        this.ledger = ledger;
        this.evaluator = evaluator;
        this.metrics = metrics;
        this.clock = clock;
    }

    @Override
    @Transactional
    public PlaceOrderResult place(PlaceOrderCommand command) {
        long start = System.nanoTime();
        UserId user = command.userId();
        Account account = accountLock.lock(user)
                .orElseThrow(() -> new NotFoundException("User " + user.value() + " was not found."));
        metrics.accountLockWaited(Duration.ofNanos(System.nanoTime() - start));

        OrderRequest request = command.request();
        String key = command.idempotencyKey();
        RequestFingerprint fingerprint = request.fingerprint();
        OptionalLong existing = idempotencyLookup.find(user, key, fingerprint);
        if (existing.isPresent()) {
            return new PlaceOrderResult(orders.findById(existing.getAsLong()), true);
        }

        Instrument instrument = instruments.findById(request.instrumentId()).orElseThrow(() ->
                new InvalidRequestException(
                        "Request validation failed: 'instrumentId' does not reference an existing instrument."));
        if (instrument.type() == InstrumentType.MONEDA) {
            throw new InvalidRequestException(
                    "Request validation failed: 'instrumentId' must reference a tradable instrument; ARS cannot be bought or sold.");
        }

        Optional<MarketQuote> quote = marketData.latestQuote(instrument.id());
        CashBalance cash = ledger.cashBalance(user);
        ShareBalance shares = ledger.shareBalance(user, instrument.id());
        OrderEvaluation evaluation = evaluator.evaluate(request, instrument, quote, account, cash, shares);
        Rejection rejection = evaluation.rejection();
        Order saved = orders.save(new NewOrder(user, instrument.id(), instrument.ticker(), request.side(),
                request.type(), evaluation.status(), evaluation.quantity(), evaluation.price(), request.amount(),
                rejection, clock.instant().truncatedTo(ChronoUnit.MICROS), key, fingerprint));
        metrics.orderProcessed(request.side(), request.type(), evaluation.status(),
                rejection == null ? null : rejection.reason());
        return new PlaceOrderResult(saved, false);
    }
}
