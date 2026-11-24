package dev.wallksys.broker.application.port.in;

public interface PlaceOrderUseCase {

    PlaceOrderResult place(PlaceOrderCommand command);
}
