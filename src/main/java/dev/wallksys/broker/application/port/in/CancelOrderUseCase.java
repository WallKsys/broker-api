package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.UserId;

public interface CancelOrderUseCase {

    CancellationResult cancel(UserId userId, long orderId);
}
