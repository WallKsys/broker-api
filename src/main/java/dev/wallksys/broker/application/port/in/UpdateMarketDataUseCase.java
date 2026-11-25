package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.Money;

import java.time.LocalDate;

public interface UpdateMarketDataUseCase {

    MarketDataResult update(InstrumentId instrumentId, Money close, Money previousClose);

    record MarketDataResult(
            InstrumentId instrumentId, String ticker, LocalDate date, Money close, Money previousClose) {
    }
}
