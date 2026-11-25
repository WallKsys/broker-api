package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.DeleteOrderUseCase;
import dev.wallksys.broker.application.port.in.ExecuteOrderUseCase;
import dev.wallksys.broker.application.port.out.AccountLock;
import dev.wallksys.broker.application.port.out.AdminOrderRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.service.DeleteOrderService;
import dev.wallksys.broker.application.service.ExecuteOrderService;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcAdminOrderRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
public class InternalToolsConfiguration {

    @Bean
    AdminOrderRepository adminOrderRepository(JdbcClient jdbc) {
        return new JdbcAdminOrderRepository(jdbc);
    }

    @Bean
    DeleteOrderUseCase deleteOrderUseCase(AccountLock lock, AdminOrderRepository adminOrders) {
        return new DeleteOrderService(lock, adminOrders);
    }

    @Bean
    ExecuteOrderUseCase executeOrderUseCase(AccountLock lock, AdminOrderRepository adminOrders,
            OrderLedgerRepository ledger) {
        return new ExecuteOrderService(lock, adminOrders, ledger);
    }
}
