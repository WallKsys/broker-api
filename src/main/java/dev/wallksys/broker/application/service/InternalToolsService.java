package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.InternalToolsUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.AdminOrderRepository;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.port.out.SeedDataRestorer;
import dev.wallksys.broker.domain.exception.InvalidRequestException;
import dev.wallksys.broker.domain.exception.NotFoundException;
import dev.wallksys.broker.domain.exception.OrderNotExecutableException;
import dev.wallksys.broker.domain.model.CreatedUser;
import dev.wallksys.broker.domain.model.Instrument;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.InstrumentType;
import dev.wallksys.broker.domain.model.Money;
import dev.wallksys.broker.domain.model.OrderRecord;
import dev.wallksys.broker.domain.model.UserId;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

public class InternalToolsService implements InternalToolsUseCase {

    private final AccountRepository accounts;
    private final AdminOrderRepository adminOrders;
    private final OrderLedgerRepository ledger;
    private final InstrumentRepository instruments;
    private final MarketDataRepository marketData;
    private final SeedDataRestorer seedDataRestorer;
    private final Clock clock;

    public InternalToolsService(AccountRepository accounts, AdminOrderRepository adminOrders,
            OrderLedgerRepository ledger, InstrumentRepository instruments, MarketDataRepository marketData,
            SeedDataRestorer seedDataRestorer, Clock clock) {
        this.accounts = accounts;
        this.adminOrders = adminOrders;
        this.ledger = ledger;
        this.instruments = instruments;
        this.marketData = marketData;
        this.seedDataRestorer = seedDataRestorer;
        this.clock = clock;
    }

    @Override
    @Transactional
    public CreatedUser createUser(String email) {
        return accounts.create(email);
    }

    @Override
    @Transactional
    public void deleteOrder(long orderId) {
        UserId owner = adminOrders.findOwner(orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        accounts.lock(owner)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        if (!adminOrders.delete(orderId)) {
            throw new NotFoundException("Order " + orderId + " was not found.");
        }
    }

    @Override
    @Transactional
    public OrderRecord executeOrder(long orderId) {
        UserId owner = adminOrders.findOwner(orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        accounts.lock(owner)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        if (!adminOrders.executeIfNew(orderId)) {
            OrderRecord current = ledger.findRecordById(orderId)
                    .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
            throw new OrderNotExecutableException(orderId, current.status());
        }
        return ledger.findRecordById(orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
    }

    @Override
    @Transactional
    public void restoreSeedData() {
        seedDataRestorer.restore();
    }

    @Override
    @Transactional
    public MarketDataResult updateMarketData(InstrumentId instrumentId, Money close, Money previousClose) {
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
        MarketDataRepository.StoredMarketData stored = marketData.upsert(
                instrumentId, close, previousClose, LocalDate.now(clock));
        return new MarketDataResult(instrument.id(), instrument.ticker(), stored.date(), stored.close(),
                stored.previousClose());
    }
}
