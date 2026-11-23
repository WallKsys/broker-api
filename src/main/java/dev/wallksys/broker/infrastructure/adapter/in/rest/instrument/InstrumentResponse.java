package dev.wallksys.broker.infrastructure.adapter.in.rest.instrument;

import dev.wallksys.broker.domain.model.InstrumentSummary;
import dev.wallksys.broker.domain.model.MarketQuote;
import dev.wallksys.broker.infrastructure.adapter.in.rest.format.ApiDecimals;

public record InstrumentResponse(long id, String ticker, String name, String type, String lastPrice,
        String dailyChangePct) {

    static InstrumentResponse from(InstrumentSummary instrument) {
        MarketQuote quote = instrument.quote();
        return new InstrumentResponse(instrument.id().value(), instrument.ticker(), instrument.name(),
                instrument.type().name(), quote == null ? null : ApiDecimals.format(quote.close()),
                quote == null ? null : quote.dailyChange()
                        .map(change -> ApiDecimals.format(change.value())).orElse(null));
    }
}
