package io.union.data.config;

import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** union-data 자동 설정: JPA Auditing 활성화 + 작성자 제공자 등록. */
@AutoConfiguration
@ConditionalOnClass(EntityManager.class)
@EnableJpaAuditing(auditorAwareRef = "unionAuditorAware")
public class UnionDataAutoConfiguration {

    @Bean(name = "unionAuditorAware")
    @ConditionalOnMissingBean(AuditorAware.class)
    public AuditorAware<String> unionAuditorAware() {
        return new UnionAuditorAware();
    }
}
