package io.union.core.exception;

import io.union.core.error.ErrorCode;

/** 비즈니스 규칙 위반 예외 (예: 잔액 부족, 중복 가입). */
public class BusinessException extends UnionException {
    public BusinessException(ErrorCode errorCode) { super(errorCode); }
    public BusinessException(ErrorCode errorCode, String message) { super(errorCode, message); }
    public BusinessException(ErrorCode errorCode, String message, Throwable cause) { super(errorCode, message, cause); }
}
