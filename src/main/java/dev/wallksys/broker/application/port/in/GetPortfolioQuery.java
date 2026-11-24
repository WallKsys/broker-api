package dev.wallksys.broker.application.port.in;

import dev.wallksys.broker.domain.model.Portfolio;
import dev.wallksys.broker.domain.model.UserId;

public interface GetPortfolioQuery {

    Portfolio get(UserId userId);
}
