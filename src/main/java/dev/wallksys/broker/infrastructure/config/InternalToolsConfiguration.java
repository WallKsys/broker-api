package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.DeleteOrderUseCase;
import dev.wallksys.broker.application.port.in.ExecuteOrderUseCase;
import dev.wallksys.broker.application.port.in.InternalToolsUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.AdminOrderRepository;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.port.out.SeedDataRestorer;
import dev.wallksys.broker.application.service.DeleteOrderService;
import dev.wallksys.broker.application.service.ExecuteOrderService;
import dev.wallksys.broker.application.service.InternalToolsService;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcSeedDataRestorer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Clock;

@Configuration
public class InternalToolsConfiguration {

    @Bean
    SeedDataRestorer seedDataRestorer(JdbcClient jdbc) {
        return new JdbcSeedDataRestorer(jdbc);
    }

    @Bean
    DeleteOrderUseCase deleteOrderUseCase(AccountRepository lock, AdminOrderRepository adminOrders) {
        return new DeleteOrderService(lock, adminOrders);
    }

    @Bean
    ExecuteOrderUseCase executeOrderUseCase(AccountRepository lock, AdminOrderRepository adminOrders,
            OrderLedgerRepository ledger) {
        return new ExecuteOrderService(lock, adminOrders, ledger);
    }

    @Bean
    InternalToolsUseCase internalToolsUseCase(AccountRepository accounts, AdminOrderRepository adminOrders,
            OrderLedgerRepository ledger, InstrumentRepository instruments, MarketDataRepository marketData,
            SeedDataRestorer seedDataRestorer, Clock clock) {
        return new InternalToolsService(
                accounts, adminOrders, ledger, instruments, marketData, seedDataRestorer, clock);
    }
}
