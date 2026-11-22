package dev.wallksys.broker.domain.model;

public enum RejectionReason {
    INSUFFICIENT_FUNDS,
    INSUFFICIENT_SHARES,
    AMOUNT_BELOW_PRICE,
    NO_MARKET_PRICE
}
