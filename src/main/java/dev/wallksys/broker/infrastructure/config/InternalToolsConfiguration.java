package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.CreateUserUseCase;
import dev.wallksys.broker.application.port.in.DeleteOrderUseCase;
import dev.wallksys.broker.application.port.in.ExecuteOrderUseCase;
import dev.wallksys.broker.application.port.in.RestoreSeedDataUseCase;
import dev.wallksys.broker.application.port.in.UpdateMarketDataUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.AdminOrderRepository;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.MarketDataWriter;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.port.out.SeedDataRestorer;
import dev.wallksys.broker.application.service.CreateUserService;
import dev.wallksys.broker.application.service.DeleteOrderService;
import dev.wallksys.broker.application.service.ExecuteOrderService;
import dev.wallksys.broker.application.service.RestoreSeedDataService;
import dev.wallksys.broker.application.service.UpdateMarketDataService;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcAdminOrderRepository;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcMarketDataWriter;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcSeedDataRestorer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Clock;

@Configuration
public class InternalToolsConfiguration {

    @Bean
    AdminOrderRepository adminOrderRepository(JdbcClient jdbc) {
        return new JdbcAdminOrderRepository(jdbc);
    }

    @Bean
    MarketDataWriter marketDataWriter(JdbcClient jdbc) {
        return new JdbcMarketDataWriter(jdbc);
    }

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
    UpdateMarketDataUseCase updateMarketDataUseCase(InstrumentRepository instruments,
            MarketDataWriter marketDataWriter, Clock clock) {
        return new UpdateMarketDataService(instruments, marketDataWriter, clock);
    }

    @Bean
    RestoreSeedDataUseCase restoreSeedDataUseCase(SeedDataRestorer seedDataRestorer) {
        return new RestoreSeedDataService(seedDataRestorer);
    }

    @Bean
    CreateUserUseCase createUserUseCase(AccountRepository userWriter) {
        return new CreateUserService(userWriter);
    }
}
