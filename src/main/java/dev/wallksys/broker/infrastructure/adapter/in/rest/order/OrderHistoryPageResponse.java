package dev.wallksys.broker.infrastructure.adapter.in.rest.order;

import dev.wallksys.broker.domain.model.OrderHistoryPage;

import java.util.List;

public record OrderHistoryPageResponse(List<OrderRecordResponse> items, String nextCursor) {

    public static OrderHistoryPageResponse from(OrderHistoryPage page) {
        return new OrderHistoryPageResponse(page.items().stream().map(OrderRecordResponse::from).toList(),
                page.nextCursor() == null ? null : page.nextCursor().encode());
    }
}
