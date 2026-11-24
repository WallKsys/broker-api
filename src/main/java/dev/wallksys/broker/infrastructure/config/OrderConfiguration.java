package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.PlaceOrderUseCase;
import dev.wallksys.broker.application.port.out.AccountLock;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.OrderRepository;
import dev.wallksys.broker.application.service.IdempotencyLookup;
import dev.wallksys.broker.application.service.PlaceOrderService;
import dev.wallksys.broker.domain.service.OrderEvaluator;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcAccountLock;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcInstrumentRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcLedgerReader;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcMarketDataRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcOrderRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Clock;

@Configuration
public class OrderConfiguration {

    @Bean
    AccountLock accountLock(JdbcClient jdbc) {
        return new JdbcAccountLock(jdbc);
    }

    @Bean
    OrderRepository orderRepository(JdbcClient jdbc) {
        return new JdbcOrderRepository(jdbc);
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
    IdempotencyLookup idempotencyLookup(OrderRepository orders, BusinessMetrics metrics) {
        return new IdempotencyLookup(orders, metrics);
    }

    @Bean
    PlaceOrderUseCase placeOrderUseCase(AccountLock accountLock, OrderRepository orders,
            InstrumentRepository instruments, MarketDataRepository marketData, LedgerReader ledger,
            BusinessMetrics metrics, Clock clock, IdempotencyLookup idempotencyLookup) {
        return new PlaceOrderService(accountLock, orders, instruments, marketData, ledger,
                new OrderEvaluator(), metrics, clock, idempotencyLookup);
    }
}
