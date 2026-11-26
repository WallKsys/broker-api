package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.CancelOrderUseCase;
import dev.wallksys.broker.application.port.in.OrderQuery;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.service.CancelOrderService;
import dev.wallksys.broker.application.service.OrderQueryService;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcOrderLedgerRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
public class OrderQueryConfiguration {

    @Bean
    JdbcOrderLedgerRepository orderLedgerRepository(JdbcClient jdbc) {
        return new JdbcOrderLedgerRepository(jdbc);
    }

    @Bean
    CancelOrderUseCase cancelOrderUseCase(AccountRepository lock, OrderLedgerRepository ledger, BusinessMetrics metrics) {
        return new CancelOrderService(lock, ledger, metrics);
    }

    @Bean
    OrderQuery orderQuery(AccountRepository accounts, OrderLedgerRepository ledger) {
        return new OrderQueryService(accounts, ledger);
    }
}
