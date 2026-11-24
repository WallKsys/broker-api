package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.InstrumentId;

public record OpenPosition(InstrumentId id, String ticker, String name, long quantity, long reservedQuantity) {
}
