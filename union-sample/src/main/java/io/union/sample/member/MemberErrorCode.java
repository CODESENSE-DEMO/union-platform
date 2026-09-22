package io.union.sample.member;

import io.union.core.error.ErrorCode;

/** 회원 도메인 에러 코드. 프레임워크 ErrorCode 계약을 구현한다. */
public enum MemberErrorCode implements ErrorCode {

    DUPLICATE_EMAIL("MEMBER_001", "이미 가입된 이메일입니다.", 409),
    INVALID_CREDENTIALS("MEMBER_002", "이메일 또는 비밀번호가 올바르지 않습니다.", 401);

    private final String code;
    private final String message;
    private final int status;

    MemberErrorCode(String code, String message, int status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String getCode() { return code; }
    @Override public String getMessage() { return message; }
    @Override public int getStatus() { return status; }
}
