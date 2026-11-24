package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.GetPortfolioQuery;
import dev.wallksys.broker.application.port.out.AccountReader;
import dev.wallksys.broker.application.port.out.LedgerReader;
import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.application.port.out.PortfolioReader;
import dev.wallksys.broker.application.service.GetPortfolioService;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcAccountReader;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcPortfolioReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
public class PortfolioConfiguration {

    @Bean
    AccountReader accountReader(JdbcClient jdbc) {
        return new JdbcAccountReader(jdbc);
    }

    @Bean
    PortfolioReader portfolioReader(JdbcClient jdbc) {
        return new JdbcPortfolioReader(jdbc);
    }

    @Bean
    GetPortfolioQuery getPortfolioQuery(AccountReader accounts, LedgerReader ledger, PortfolioReader portfolios,
                                        MarketDataRepository marketData) {
        return new GetPortfolioService(accounts, ledger, portfolios, marketData);
    }
}
