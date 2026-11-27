package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.CancelOrderUseCase;
import dev.wallksys.broker.application.port.in.CashMovementUseCase;
import dev.wallksys.broker.application.port.in.GetPortfolioQuery;
import dev.wallksys.broker.application.port.in.OrderQuery;
import dev.wallksys.broker.application.port.in.PlaceOrderUseCase;
import dev.wallksys.broker.application.port.in.SearchInstrumentsQuery;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.service.CancelOrderService;
import dev.wallksys.broker.application.service.CashMovementService;
import dev.wallksys.broker.application.service.GetPortfolioService;
import dev.wallksys.broker.application.service.IdempotentMutationGuard;
import dev.wallksys.broker.application.service.OrderQueryService;
import dev.wallksys.broker.application.service.PlaceOrderService;
import dev.wallksys.broker.application.service.SearchInstrumentsService;
import dev.wallksys.broker.domain.service.CashMovementEvaluator;
import dev.wallksys.broker.domain.service.OrderEvaluator;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcAccountRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcInstrumentRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcLedgerReader;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcMarketDataRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcOrderLedgerRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Clock;

/** Core application beans: clock, repositories, guard and public use cases. */
@Configuration
public class ApplicationConfiguration {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    AccountRepository accountRepository(JdbcClient jdbc) {
        return new JdbcAccountRepository(jdbc);
    }

    @Bean
    InstrumentRepository instrumentRepository(JdbcClient jdbc) {
        return new JdbcInstrumentRepository(jdbc);
    }

    @Bean
    MarketDataRepository marketDataRepository(JdbcClient jdbc) {
        return new JdbcMarketDataRepository(jdbc);
    }

    @Bean
    JdbcOrderLedgerRepository orderLedgerRepository(JdbcClient jdbc) {
        return new JdbcOrderLedgerRepository(jdbc);
    }

    @Bean
    LedgerReader ledgerReader(JdbcClient jdbc) {
        return new JdbcLedgerReader(jdbc);
    }

    @Bean
    IdempotentMutationGuard idempotentMutationGuard(AccountRepository accounts, OrderLedgerRepository orders,
            BusinessMetrics metrics, Clock clock) {
        return new IdempotentMutationGuard(accounts, orders, metrics, clock);
    }

    @Bean
    PlaceOrderUseCase placeOrderUseCase(IdempotentMutationGuard guard, OrderLedgerRepository orders,
            InstrumentRepository instruments, MarketDataRepository marketData, LedgerReader ledger,
            BusinessMetrics metrics) {
        return new PlaceOrderService(guard, orders, instruments, marketData, ledger,
                new OrderEvaluator(), metrics);
    }

    @Bean
    CancelOrderUseCase cancelOrderUseCase(AccountRepository lock, OrderLedgerRepository ledger,
            BusinessMetrics metrics) {
        return new CancelOrderService(lock, ledger, metrics);
    }

    @Bean
    OrderQuery orderQuery(AccountRepository accounts, OrderLedgerRepository ledger) {
        return new OrderQueryService(accounts, ledger);
    }

    @Bean
    CashMovementUseCase cashMovementUseCase(IdempotentMutationGuard guard, OrderLedgerRepository movements,
            InstrumentRepository instruments, LedgerReader ledger, BusinessMetrics metrics) {
        return new CashMovementService(guard, movements, instruments, ledger, new CashMovementEvaluator(),
                metrics);
    }

    @Bean
    GetPortfolioQuery getPortfolioQuery(AccountRepository accounts, LedgerReader ledger,
            MarketDataRepository marketData) {
        return new GetPortfolioService(accounts, ledger, marketData);
    }

    @Bean
    SearchInstrumentsQuery searchInstrumentsQuery(InstrumentRepository repository) {
        return new SearchInstrumentsService(repository);
    }
}
