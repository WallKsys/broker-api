package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.MarketQuote;

import java.util.Optional;

public interface MarketDataRepository {

    Optional<MarketQuote> latestQuote(InstrumentId instrumentId);
}
