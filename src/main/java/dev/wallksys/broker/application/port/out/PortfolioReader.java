package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.Fill;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.UserId;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface PortfolioReader {

    List<OpenPosition> openPositions(UserId userId);

    Map<InstrumentId, List<Fill>> fills(UserId userId, Set<InstrumentId> instrumentIds);
}
