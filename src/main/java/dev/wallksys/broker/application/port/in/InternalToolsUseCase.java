package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.CreatedUser;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.Money;

import java.time.LocalDate;

public interface InternalToolsUseCase {

    CreatedUser createUser(String email);

    void restoreSeedData();

    MarketDataResult updateMarketData(InstrumentId instrumentId, Money close, Money previousClose);

    record MarketDataResult(
            InstrumentId instrumentId, String ticker, LocalDate date, Money close, Money previousClose) {
    }
}
