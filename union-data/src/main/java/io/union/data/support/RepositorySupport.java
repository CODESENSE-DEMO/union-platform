package io.union.data.support;

import io.union.core.exception.EntityNotFoundException;
import org.springframework.data.repository.CrudRepository;

/**
 * 리포지토리 조회 편의 메서드.
 *
 * <pre>
 * Member member = RepositorySupport.getOrThrow(memberRepository, id, "Member");
 * </pre>
 */
public final class RepositorySupport {

    private RepositorySupport() {}

    public static <T, ID> T getOrThrow(CrudRepository<T, ID> repository, ID id, String entityName) {
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException(entityName, id));
    }
}
