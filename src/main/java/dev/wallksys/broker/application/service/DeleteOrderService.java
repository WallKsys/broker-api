package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.DeleteOrderUseCase;
import dev.wallksys.broker.application.port.out.AccountRepository;
import dev.wallksys.broker.application.port.out.AdminOrderRepository;
import dev.wallksys.broker.domain.exception.NotFoundException;
import dev.wallksys.broker.domain.model.UserId;
import org.springframework.transaction.annotation.Transactional;

public class DeleteOrderService implements DeleteOrderUseCase {

    private final AccountRepository lock;
    private final AdminOrderRepository adminOrders;

    public DeleteOrderService(AccountRepository lock, AdminOrderRepository adminOrders) {
        this.lock = lock;
        this.adminOrders = adminOrders;
    }

    @Override
    @Transactional
    public void delete(long orderId) {
        UserId owner = adminOrders.findOwner(orderId)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        lock.lock(owner)
                .orElseThrow(() -> new NotFoundException("Order " + orderId + " was not found."));
        if (!adminOrders.delete(orderId)) {
            throw new NotFoundException("Order " + orderId + " was not found.");
        }
    }
}
