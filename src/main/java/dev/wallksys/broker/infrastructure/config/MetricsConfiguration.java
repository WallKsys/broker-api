package dev.wallksys.broker.infrastructure.config;

import dev.wallksys.broker.application.port.out.BusinessMetrics;
import dev.wallksys.broker.infrastructure.adapter.out.metrics.MicrometerBusinessMetrics;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfiguration {

    @Bean
    BusinessMetrics businessMetrics(MeterRegistry registry) {
        return new MicrometerBusinessMetrics(registry);
    }
}
