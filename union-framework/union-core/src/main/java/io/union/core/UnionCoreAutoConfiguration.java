package io.union.core;

import io.union.core.event.DomainEventPublisher;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/** union-core 자동 설정. */
@AutoConfiguration
public class UnionCoreAutoConfiguration {

    @Bean
    public DomainEventPublisher domainEventPublisher() {
        return new DomainEventPublisher();
    }
}
