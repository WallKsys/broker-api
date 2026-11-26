package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.CashMovementRepository;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.service.CashMovementService;
import dev.wallksys.broker.application.service.IdempotencyLookup;
import dev.wallksys.broker.domain.service.CashMovementEvaluator;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcCashMovementRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Clock;

@Configuration
public class CashMovementConfiguration {

    @Bean
    CashMovementRepository cashMovementRepository(JdbcClient jdbc) {
        return new JdbcCashMovementRepository(jdbc);
    }

    @Bean
    CashMovementService cashMovementService(AccountRepository accountLock, CashMovementRepository movements,
            InstrumentRepository instruments, LedgerReader ledger, BusinessMetrics metrics, Clock clock,
            IdempotencyLookup idempotencyLookup) {
        return new CashMovementService(accountLock, movements, instruments, ledger, new CashMovementEvaluator(),
                metrics, clock, idempotencyLookup);
    }
}
