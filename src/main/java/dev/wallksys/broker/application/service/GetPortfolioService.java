package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.GetPortfolioQuery;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.OpenPosition;
import dev.wallksys.broker.application.port.out.PortfolioReader;
import dev.wallksys.broker.domain.exception.NotFoundException;
import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.domain.model.Fill;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.MarketQuote;
import dev.wallksys.broker.domain.model.Portfolio;
import dev.wallksys.broker.domain.model.Position;
import dev.wallksys.broker.domain.model.UserId;
import dev.wallksys.broker.domain.service.AverageCostCalculator;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class GetPortfolioService implements GetPortfolioQuery {

    private final AccountRepository accounts;
    private final LedgerReader ledger;
    private final PortfolioReader portfolios;
    private final MarketDataRepository marketData;

    public GetPortfolioService(AccountRepository accounts, LedgerReader ledger, PortfolioReader portfolios,
                               MarketDataRepository marketData) {
        this.accounts = accounts;
        this.ledger = ledger;
        this.portfolios = portfolios;
        this.marketData = marketData;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Portfolio get(UserId userId) {
        accounts.find(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId.value() + " was not found."));
        CashBalance cash = ledger.cashBalance(userId);
        List<OpenPosition> openPositions = portfolios.openPositions(userId);
        if (openPositions.isEmpty()) {
            return Portfolio.from(cash, List.of());
        }

        Set<InstrumentId> ids = openPositions.stream().map(OpenPosition::id).collect(Collectors.toSet());
        Map<InstrumentId, List<Fill>> fills = portfolios.fills(userId, ids);
        Map<InstrumentId, MarketQuote> quotes = marketData.latestQuotes(ids);
        List<Position> positions = openPositions.stream()
                .map(open -> Position.from(open.id(), open.ticker(), open.name(), open.quantity(),
                        open.reservedQuantity(), Optional.ofNullable(quotes.get(open.id())),
                        AverageCostCalculator.averageCost(fills.getOrDefault(open.id(), List.of()))))
                .toList();
        return Portfolio.from(cash, positions);
    }
}
