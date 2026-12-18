package io.union.core;

import io.union.core.context.UnionContext;
import io.union.core.error.CommonErrorCode;
import io.union.core.response.ApiResponse;
import io.union.core.response.PageResponse;
import io.union.core.util.Assert;
import io.union.core.exception.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiResponseTest {

    @AfterEach
    void tearDown() { UnionContext.clear(); }

    @Test
    void ok_응답은_traceId를_포함한다() {
        UnionContext.setTraceId("trace-1");
        ApiResponse<String> res = ApiResponse.ok("hello");
        assertThat(res.isSuccess()).isTrue();
        assertThat(res.getCode()).isEqualTo("OK");
        assertThat(res.getData()).isEqualTo("hello");
        assertThat(res.getTraceId()).isEqualTo("trace-1");
    }

    @Test
    void fail_응답은_에러코드를_노출한다() {
        ApiResponse<Void> res = ApiResponse.fail(CommonErrorCode.NOT_FOUND);
        assertThat(res.isSuccess()).isFalse();
        assertThat(res.getCode()).isEqualTo("COMMON_404");
    }

    @Test
    void pageResponse_계산() {
        PageResponse<Integer> page = PageResponse.of(List.of(1, 2, 3), 0, 3, 7);
        assertThat(page.totalPages()).isEqualTo(3);
        assertThat(page.first()).isTrue();
        assertThat(page.last()).isFalse();
        assertThat(page.map(i -> i * 2).content()).containsExactly(2, 4, 6);
    }

    @Test
    void assert_실패시_BusinessException() {
        assertThatThrownBy(() -> Assert.isTrue(false, CommonErrorCode.CONFLICT))
                .isInstanceOf(BusinessException.class)
                .hasMessage(CommonErrorCode.CONFLICT.getMessage());
    }
}
