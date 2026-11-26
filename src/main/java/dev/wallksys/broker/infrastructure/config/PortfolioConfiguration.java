package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.GetPortfolioQuery;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.service.GetPortfolioService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PortfolioConfiguration {

    @Bean
    GetPortfolioQuery getPortfolioQuery(AccountRepository accounts, LedgerReader ledger,
                                        MarketDataRepository marketData) {
        return new GetPortfolioService(accounts, ledger, marketData);
    }
}
