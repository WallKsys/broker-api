package dev.wallksys.broker.infrastructure.adapter.in.rest.portfolio;

import dev.wallksys.broker.domain.model.CashBalance;
import dev.wallksys.broker.infrastructure.adapter.in.rest.format.ApiDecimals;

record CashResponse(String total, String reserved, String available) {

    static CashResponse from(CashBalance cash) {
        return new CashResponse(ApiDecimals.format(cash.cash()), ApiDecimals.format(cash.reserved()),
                ApiDecimals.format(cash.available()));
    }
}
