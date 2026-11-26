package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.GetOrderQuery;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.domain.exception.NotFoundException;
import dev.wallksys.broker.domain.model.OrderRecord;
import dev.wallksys.broker.domain.model.UserId;
import org.springframework.transaction.annotation.Transactional;

public class GetOrderService implements GetOrderQuery {

    private final AccountRepository accounts;
    private final OrderLedgerRepository ledger;

    public GetOrderService(AccountRepository accounts, OrderLedgerRepository ledger) {
        this.accounts = accounts;
        this.ledger = ledger;
    }

    @Override
    @Transactional(readOnly = true)
    public OrderRecord get(UserId userId, long orderId) {
        accounts.find(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId.value() + " was not found."));
        return ledger.findRecord(userId, orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
    }
}
