package dev.wallksys.broker.infrastructure.adapter.out.persistence;

import dev.wallksys.broker.application.port.out.MarketDataRepository;
import dev.wallksys.broker.domain.model.InstrumentId;
import dev.wallksys.broker.domain.model.MarketQuote;
import dev.wallksys.broker.domain.model.Money;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.math.BigDecimal;
import java.util.Optional;

public class JdbcMarketDataRepository implements MarketDataRepository {

    static final String LATEST_QUOTE_SQL = """
            SELECT close, previousclose, date
            FROM marketdata
            WHERE instrumentid = :instrumentId
            ORDER BY date DESC
            LIMIT 1
            """;

    private final JdbcClient jdbc;

    public JdbcMarketDataRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<MarketQuote> latestQuote(InstrumentId instrumentId) {
        return jdbc.sql(LATEST_QUOTE_SQL).param("instrumentId", instrumentId.value())
                .query((rs, rowNum) -> {
                    BigDecimal previousClose = rs.getBigDecimal("previousclose");
                    return new MarketQuote(Money.of(rs.getBigDecimal("close")),
                            previousClose == null ? null : Money.of(previousClose));
                }).optional();
    }
}
