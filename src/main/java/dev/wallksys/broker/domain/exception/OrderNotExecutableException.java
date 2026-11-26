package dev.wallksys.broker.domain.exception;

import dev.wallksys.broker.domain.model.OrderStatus;

public non-sealed class OrderNotExecutableException extends DomainException {

    public OrderNotExecutableException(long orderId, OrderStatus status) {
        super("Order " + orderId + " cannot be executed because its status is " + status
                + ". Only NEW orders can be executed.");
    }
}
