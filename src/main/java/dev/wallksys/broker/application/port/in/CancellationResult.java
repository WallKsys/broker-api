package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.OrderRecord;

public record CancellationResult(OrderRecord order, boolean alreadyCancelled) {
}
