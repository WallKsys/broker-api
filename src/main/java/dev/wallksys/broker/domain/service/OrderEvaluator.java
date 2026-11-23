package dev.wallksys.broker.domain.service;

import dev.wallksys.broker.domain.model.Account;
import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.domain.model.Instrument;
import dev.wallksys.broker.domain.model.MarketQuote;
import dev.wallksys.broker.domain.model.Money;
import dev.wallksys.broker.domain.model.OrderEvaluation;
import dev.wallksys.broker.domain.model.OrderRequest;
import dev.wallksys.broker.domain.model.OrderSide;
import dev.wallksys.broker.domain.model.OrderStatus;
import dev.wallksys.broker.domain.model.OrderType;
import dev.wallksys.broker.domain.model.Rejection;
import dev.wallksys.broker.domain.model.RejectionReason;
import dev.wallksys.broker.domain.model.ShareBalance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

/**
 * Pure business rules that decide the outcome of an order (spec 005, plan.md § Order evaluation).
 */
public class OrderEvaluator {

    public OrderEvaluation evaluate(
            OrderRequest request, Instrument instrument, Optional<MarketQuote> quote, Account account,
            CashBalance cash, ShareBalance shares) {
        Money price = referencePrice(request, quote);
        if (price == null) {
            long quantity = request.byQuantity() ? request.quantity() : 0;
            return rejected(RejectionReason.NO_MARKET_PRICE,
                    "No market price is available for " + instrument.ticker()
                            + "; MARKET orders cannot be executed.",
                    quantity, null);
        }
        long quantity = quantity(request, price);
        if (quantity == 0) {
            return rejected(RejectionReason.AMOUNT_BELOW_PRICE,
                    "The amount ARS " + request.amount().amount().toPlainString() + " is not enough to "
                            + (request.side() == OrderSide.BUY ? "buy" : "sell")
                            + " one share of " + instrument.ticker()
                            + " at ARS " + price.amount().toPlainString() + ".",
                    quantity, price);
        }
        OrderStatus status = request.type() == OrderType.MARKET ? OrderStatus.FILLED : OrderStatus.NEW;
        if (request.side() == OrderSide.BUY) {
            Money total = price.times(BigDecimal.valueOf(quantity));
            if (total.isGreaterThan(cash.available())) {
                return rejected(RejectionReason.INSUFFICIENT_FUNDS,
                        "Insufficient available cash in account " + account.accountNumber()
                                + ": required ARS " + total.amount().toPlainString()
                                + ", available ARS " + cash.available().amount().toPlainString() + ".",
                        quantity, price);
            }
        } else if (quantity > shares.available()) {
            return rejected(RejectionReason.INSUFFICIENT_SHARES,
                    "Insufficient available shares of " + instrument.ticker()
                            + " in account " + account.accountNumber()
                            + ": required " + quantity + ", available " + shares.available() + ".",
                    quantity, price);
        }
        return new OrderEvaluation(status, quantity, price, null);
    }

    private static Money referencePrice(OrderRequest request, Optional<MarketQuote> quote) {
        if (request.type() == OrderType.MARKET) {
            return quote.map(MarketQuote::close).orElse(null);
        }
        return request.price();
    }

    private static long quantity(OrderRequest request, Money price) {
        if (request.byQuantity()) {
            return request.quantity();
        }
        return request.amount().amount().divide(price.amount(), 0, RoundingMode.DOWN).longValueExact();
    }

    private static OrderEvaluation rejected(
            RejectionReason reason, String message, long quantity, Money price) {
        return new OrderEvaluation(OrderStatus.REJECTED, quantity, price, new Rejection(reason, message));
    }
}
