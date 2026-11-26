package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.UpdateMarketDataUseCase;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.domain.exception.InvalidRequestException;
import dev.wallksys.broker.domain.exception.NotFoundException;
import dev.wallksys.broker.domain.model.Instrument;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.InstrumentType;
import dev.wallksys.broker.domain.model.Money;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

public class UpdateMarketDataService implements UpdateMarketDataUseCase {

    private final InstrumentRepository instruments;
    private final MarketDataRepository marketDataWriter;
    private final Clock clock;

    public UpdateMarketDataService(
            InstrumentRepository instruments, MarketDataRepository marketDataWriter, Clock clock) {
        this.instruments = instruments;
        this.marketDataWriter = marketDataWriter;
        this.clock = clock;
    }

    @Override
    @Transactional
    public MarketDataResult update(InstrumentId instrumentId, Money close, Money previousClose) {
        if (close == null || !close.isGreaterThan(Money.ZERO)) {
            throw new InvalidRequestException("Request validation failed: 'close' must be greater than 0.");
        }
        if (previousClose != null && !previousClose.isGreaterThan(Money.ZERO)) {
            throw new InvalidRequestException("Request validation failed: 'previousClose' must be greater than 0.");
        }
        Instrument instrument = instruments.findById(instrumentId)
                .orElseThrow(() -> new NotFoundException("Instrument " + instrumentId.value() + " was not found."));
        if (instrument.type() == InstrumentType.MONEDA) {
            throw new InvalidRequestException(
                    "Request validation failed: 'instrumentId' must reference a tradable instrument; ARS has no market data.");
        }
        MarketDataRepository.StoredMarketData stored = marketDataWriter.upsert(
                instrumentId, close, previousClose, LocalDate.now(clock));
        return new MarketDataResult(instrument.id(), instrument.ticker(), stored.date(), stored.close(),
                stored.previousClose());
    }
}
