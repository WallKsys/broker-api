package dev.wallksys.broker.infrastructure.adapter.in.rest.order;

import dev.wallksys.broker.domain.model.CursorPage;
import dev.wallksys.broker.domain.model.HistoryCursor;
import dev.wallksys.broker.domain.model.OrderRecord;

import java.util.List;

public record OrderHistoryPageResponse(List<OrderRecordResponse> items, String nextCursor) {

    public static OrderHistoryPageResponse from(CursorPage<OrderRecord, HistoryCursor> page) {
        return new OrderHistoryPageResponse(page.items().stream().map(OrderRecordResponse::from).toList(),
                page.nextCursor() == null ? null : page.nextCursor().encode());
    }
}
