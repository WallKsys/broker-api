package dev.wallksys.broker.application.port.in;

public interface DepositCashUseCase {

    CashMovementResult deposit(CashMovementCommand command);
}
