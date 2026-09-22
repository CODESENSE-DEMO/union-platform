package io.union.core.exception;

import io.union.core.error.ErrorCode;

/**
 * Union Framework 최상위 런타임 예외. ErrorCode 를 반드시 가진다.
 */
public class UnionException extends RuntimeException {

    private final ErrorCode errorCode;

    public UnionException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public UnionException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public UnionException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
