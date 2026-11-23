package dev.wallksys.broker.application.port.out;

import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.ShareBalance;
import dev.wallksys.broker.domain.model.UserId;

public interface LedgerReader {

    CashBalance cashBalance(UserId userId);

    ShareBalance shareBalance(UserId userId, InstrumentId instrumentId);
}
