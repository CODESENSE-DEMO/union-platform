package io.union.data.support;

import io.union.core.response.PageResponse;
import org.springframework.data.domain.Page;

/** Spring Data {@link Page} 를 프레임워크 {@link PageResponse} 로 변환한다. */
public final class PageResponses {

    private PageResponses() {}

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast());
    }
}
