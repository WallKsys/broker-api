package dev.wallksys.broker.application.port.in;

public interface WithdrawCashUseCase {

    CashMovementResult withdraw(CashMovementCommand command);
}
