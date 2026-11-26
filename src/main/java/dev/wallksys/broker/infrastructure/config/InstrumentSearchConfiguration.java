package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.in.SearchInstrumentsQuery;
import dev.wallksys.broker.application.port.out.InstrumentRepository;
import dev.wallksys.broker.application.service.SearchInstrumentsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InstrumentSearchConfiguration {

    @Bean
    SearchInstrumentsQuery searchInstrumentsQuery(InstrumentRepository repository) {
        return new SearchInstrumentsService(repository);
    }
}
