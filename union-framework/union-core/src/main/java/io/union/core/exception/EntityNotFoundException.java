package io.union.core.exception;

import io.union.core.error.CommonErrorCode;
import io.union.core.error.ErrorCode;

/** 조회 대상이 존재하지 않을 때 발생. */
public class EntityNotFoundException extends UnionException {
    public EntityNotFoundException(String entityName, Object id) {
        super(CommonErrorCode.NOT_FOUND, entityName + "(id=" + id + ")을(를) 찾을 수 없습니다.");
    }
    public EntityNotFoundException(ErrorCode errorCode) { super(errorCode); }
    public EntityNotFoundException(ErrorCode errorCode, String message) { super(errorCode, message); }
}
