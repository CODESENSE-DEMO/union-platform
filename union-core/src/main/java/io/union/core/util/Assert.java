package io.union.core.util;

import io.union.core.error.CommonErrorCode;
import io.union.core.error.ErrorCode;
import io.union.core.exception.BusinessException;

import java.util.Collection;

/**
 * 비즈니스 검증용 단언 유틸리티. 실패 시 {@link BusinessException} 을 던진다.
 *
 * <pre>
 * Assert.isTrue(balance >= amount, AccountErrorCode.INSUFFICIENT_BALANCE);
 * </pre>
 */
public final class Assert {

    private Assert() {}

    public static void isTrue(boolean condition, ErrorCode errorCode) {
        if (!condition) throw new BusinessException(errorCode);
    }

    public static void isTrue(boolean condition, ErrorCode errorCode, String message) {
        if (!condition) throw new BusinessException(errorCode, message);
    }

    public static void notNull(Object obj, ErrorCode errorCode) {
        if (obj == null) throw new BusinessException(errorCode);
    }

    public static void notNull(Object obj, String message) {
        if (obj == null) throw new BusinessException(CommonErrorCode.INVALID_INPUT, message);
    }

    public static void hasText(String text, String message) {
        if (text == null || text.isBlank()) throw new BusinessException(CommonErrorCode.INVALID_INPUT, message);
    }

    public static void notEmpty(Collection<?> collection, String message) {
        if (collection == null || collection.isEmpty()) throw new BusinessException(CommonErrorCode.INVALID_INPUT, message);
    }
}
