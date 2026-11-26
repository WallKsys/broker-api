package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.ExecuteOrderUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.AdminOrderRepository;
import dev.wallksys.broker.application.port.out.OrderLedgerRepository;
import dev.wallksys.broker.domain.exception.NotFoundException;
import dev.wallksys.broker.domain.exception.OrderNotExecutableException;
import dev.wallksys.broker.domain.model.OrderRecord;
import dev.wallksys.broker.domain.model.UserId;
import org.springframework.transaction.annotation.Transactional;

public class ExecuteOrderService implements ExecuteOrderUseCase {

    private final AccountRepository lock;
    private final AdminOrderRepository adminOrders;
    private final OrderLedgerRepository ledger;

    public ExecuteOrderService(AccountRepository lock, AdminOrderRepository adminOrders, OrderLedgerRepository ledger) {
        this.lock = lock;
        this.adminOrders = adminOrders;
        this.ledger = ledger;
    }

    @Override
    @Transactional
    public OrderRecord execute(long orderId) {
        UserId owner = adminOrders.findOwner(orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        lock.lock(owner)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        if (!adminOrders.executeIfNew(orderId)) {
            OrderRecord current = ledger.findRecordById(orderId)
                    .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
            throw new OrderNotExecutableException(orderId, current.status());
        }
        return ledger.findRecordById(orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
    }
}
