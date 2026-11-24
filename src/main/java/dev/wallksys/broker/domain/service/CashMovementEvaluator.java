package dev.wallksys.broker.domain.service;

import dev.wallksys.broker.domain.model.Account;
import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.domain.model.CashMovementRequest;
import dev.wallksys.broker.domain.model.Money;
import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.OrderStatus;
import dev.wallksys.broker.domain.model.Rejection;
import dev.wallksys.broker.domain.model.RejectionReason;

public final class CashMovementEvaluator {

    public Evaluation evaluate(CashMovementRequest request, Account account, CashBalance cash) {
        if (request.side() == OrderSide.CASH_IN) {
            return new Evaluation(OrderStatus.FILLED, null);
        }
        Money available = cash.available();
        if (request.amount().isGreaterThan(available)) {
            return new Evaluation(OrderStatus.REJECTED, new Rejection(RejectionReason.INSUFFICIENT_FUNDS,
                    "Insufficient available cash in account " + account.accountNumber()
                            + ": required ARS " + request.amount().amount().toPlainString()
                            + ", available ARS " + available.amount().toPlainString() + "."));
        }
        return new Evaluation(OrderStatus.FILLED, null);
    }

    public record Evaluation(OrderStatus status, Rejection rejection) {
    }
}
