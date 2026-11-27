package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.CashMovementUseCase;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository.NewCashMovement;
import dev.wallksys.broker.domain.model.Account;
import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.domain.model.CashMovement;
import dev.wallksys.broker.domain.model.CashMovementRequest;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.OrderType;
import dev.wallksys.broker.domain.model.Rejection;
import dev.wallksys.broker.domain.model.RequestFingerprint;
import dev.wallksys.broker.domain.model.UserId;
import dev.wallksys.broker.domain.service.CashMovementEvaluator;
import org.springframework.transaction.annotation.Transactional;

import java.util.OptionalLong;

public class CashMovementService implements CashMovementUseCase {

    private final IdempotentMutationGuard guard;
    private final OrderLedgerRepository movements;
    private final InstrumentRepository instruments;
    private final LedgerReader ledger;
    private final CashMovementEvaluator evaluator;
    private final BusinessMetrics metrics;

    public CashMovementService(IdempotentMutationGuard guard, OrderLedgerRepository movements,
            InstrumentRepository instruments, LedgerReader ledger, CashMovementEvaluator evaluator,
            BusinessMetrics metrics) {
        this.guard = guard;
        this.movements = movements;
        this.instruments = instruments;
        this.ledger = ledger;
        this.evaluator = evaluator;
        this.metrics = metrics;
    }

    @Override
    @Transactional
    public CashMovementResult deposit(CashMovementCommand command) {
        return process(command);
    }

    @Override
    @Transactional
    public CashMovementResult withdraw(CashMovementCommand command) {
        return process(command);
    }

    private CashMovementResult process(CashMovementCommand command) {
        UserId userId = command.userId();
        Account account = guard.lock(userId);

        CashMovementRequest request = command.request();
        String key = command.idempotencyKey();
        RequestFingerprint fingerprint = request.fingerprint();
        OptionalLong existing = guard.find(userId, key, fingerprint);
        if (existing.isPresent()) {
            return new CashMovementResult(movements.findCashMovement(existing.getAsLong()), true);
        }

        CashBalance cash = ledger.cashBalance(userId);
        CashMovementEvaluator.Evaluation evaluation = evaluator.evaluate(request, account, cash);
        Rejection rejection = evaluation.rejection();
        InstrumentId instrumentId = instruments.findCashInstrument()
                .orElseThrow(() -> new IllegalStateException("ARS cash instrument is missing."));
        CashMovement saved = movements.save(new NewCashMovement(userId, instrumentId, request.side(),
                evaluation.status(), request.amount(), rejection, guard.now(),
                key, fingerprint));
        metrics.orderProcessed(request.side(), OrderType.MARKET, evaluation.status(),
                rejection == null ? null : rejection.reason());
        return new CashMovementResult(saved, false);
    }
}
