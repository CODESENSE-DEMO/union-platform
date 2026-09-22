package io.union.data.config;

import io.union.core.context.UnionContext;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

/** 현재 요청 컨텍스트의 사용자 ID 를 Auditing 작성자로 사용한다. 없으면 "system". */
public class UnionAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        return Optional.of(UnionContext.getUserId().orElse("system"));
    }
}
