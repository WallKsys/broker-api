package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.PlaceOrderUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.service.IdempotentMutationGuard;
import dev.wallksys.broker.application.service.PlaceOrderService;
import dev.wallksys.broker.domain.service.OrderEvaluator;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcAccountRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcInstrumentRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcLedgerReader;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcMarketDataRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Clock;

@Configuration
public class OrderConfiguration {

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
}
