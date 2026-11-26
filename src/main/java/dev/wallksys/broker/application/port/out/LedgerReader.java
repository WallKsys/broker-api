package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.domain.model.Fill;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.ShareBalance;
import dev.wallksys.broker.domain.model.UserId;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Aggregations over the orders ledger, computed in SQL (TEC-17). */
public interface LedgerReader {

    CashBalance cashBalance(UserId userId);

    ShareBalance shareBalance(UserId userId, InstrumentId instrumentId);

    List<OpenPosition> openPositions(UserId userId);

    Map<InstrumentId, List<Fill>> fills(UserId userId, Set<InstrumentId> instrumentIds);

    record OpenPosition(InstrumentId id, String ticker, String name, long quantity, long reservedQuantity) {
    }
}
