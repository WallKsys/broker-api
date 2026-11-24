package dev.wallksys.broker.infrastructure.adapter.in.rest.portfolio;

import dev.wallksys.broker.application.port.in.GetPortfolioQuery;
import dev.wallksys.broker.domain.model.UserId;
import dev.wallksys.broker.infrastructure.adapter.in.rest.identity.RequesterId;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PortfolioController {

    private final GetPortfolioQuery portfolio;

    public PortfolioController(GetPortfolioQuery portfolio) {
        this.portfolio = portfolio;
    }

    @GetMapping("/api/v1/portfolio")
    public PortfolioResponse get(@RequesterId UserId userId) {
        return PortfolioResponse.from(portfolio.get(userId));
    }
}
