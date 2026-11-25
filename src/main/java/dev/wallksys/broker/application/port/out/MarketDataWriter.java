package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.Money;

import java.time.LocalDate;

public interface MarketDataWriter {

    StoredMarketData upsert(InstrumentId instrumentId, Money close, Money previousClose, LocalDate date);

    record StoredMarketData(LocalDate date, Money close, Money previousClose) {
    }
}
