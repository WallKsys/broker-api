package dev.wallksys.broker.infrastructure.adapter.in.rest.internal;

import dev.wallksys.broker.application.port.in.GetPortfolioQuery;
import dev.wallksys.broker.domain.model.UserId;
import dev.wallksys.broker.infrastructure.adapter.in.rest.portfolio.PortfolioResponse;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@ConditionalOnProperty(name = "broker.internal-tools.enabled", havingValue = "true")
public class InternalPortfolioController {

    private final GetPortfolioQuery portfolio;

    public InternalPortfolioController(GetPortfolioQuery portfolio) {
        this.portfolio = portfolio;
    }

    @GetMapping("/api/internal/users/{userId}/portfolio")
    public PortfolioResponse get(@PathVariable @Positive int userId) {
        return PortfolioResponse.from(portfolio.get(new UserId(userId)));
    }
}
