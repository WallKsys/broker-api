package dev.wallksys.broker.infrastructure.adapter.in.rest.portfolio;

import dev.wallksys.broker.domain.model.Portfolio;
import dev.wallksys.broker.infrastructure.adapter.in.rest.format.ApiDecimals;

import java.util.List;

public record PortfolioResponse(String totalValue, CashResponse cash, List<PositionResponse> positions,
                                List<WarningResponse> warnings) {

    public static PortfolioResponse from(Portfolio portfolio) {
        return new PortfolioResponse(ApiDecimals.format(portfolio.totalValue()), CashResponse.from(portfolio.cash()),
                portfolio.positions().stream().map(PositionResponse::from).toList(),
                portfolio.warnings().stream().map(WarningResponse::from).toList());
    }
}
