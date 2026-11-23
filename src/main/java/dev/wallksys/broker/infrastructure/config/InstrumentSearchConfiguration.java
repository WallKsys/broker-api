package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.SearchInstrumentsQuery;
import dev.wallksys.broker.application.port.out.InstrumentSearchRepository;
import dev.wallksys.broker.application.service.SearchInstrumentsService;
import dev.wallksys.broker.infrastructure.adapter.out.persistence.JdbcInstrumentSearchRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

@Configuration
public class InstrumentSearchConfiguration {

    @Bean
    InstrumentSearchRepository instrumentSearchRepository(JdbcClient jdbcClient) {
        return new JdbcInstrumentSearchRepository(jdbcClient);
    }

    @Bean
    SearchInstrumentsQuery searchInstrumentsQuery(InstrumentSearchRepository repository) {
        return new SearchInstrumentsService(repository);
    }
}
