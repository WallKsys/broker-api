package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.CashMovementUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.application.service.CashMovementService;
import dev.wallksys.broker.application.service.IdempotencyLookup;
import dev.wallksys.broker.domain.service.CashMovementEvaluator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class CashMovementConfiguration {

    @Bean
    CashMovementUseCase cashMovementUseCase(AccountRepository accountLock, OrderLedgerRepository movements,
            InstrumentRepository instruments, LedgerReader ledger, BusinessMetrics metrics, Clock clock,
            IdempotencyLookup idempotencyLookup) {
        return new CashMovementService(accountLock, movements, instruments, ledger, new CashMovementEvaluator(),
                metrics, clock, idempotencyLookup);
    }
}
