package dev.wallksys.broker.infrastructure.adapter.in.rest.portfolio;

import dev.wallksys.broker.domain.model.Portfolio.PortfolioWarning;

record WarningResponse(String code, String message) {

    static WarningResponse from(PortfolioWarning warning) {
        return new WarningResponse(warning.code().name(), warning.message());
    }
}
