package io.union.core.error;

/**
 * 프레임워크 공통 에러 코드.
 */
public enum CommonErrorCode implements ErrorCode {

    INVALID_INPUT("COMMON_400", "잘못된 입력값입니다.", 400),
    UNAUTHORIZED("COMMON_401", "인증이 필요합니다.", 401),
    FORBIDDEN("COMMON_403", "접근 권한이 없습니다.", 403),
    NOT_FOUND("COMMON_404", "요청한 리소스를 찾을 수 없습니다.", 404),
    METHOD_NOT_ALLOWED("COMMON_405", "지원하지 않는 HTTP 메서드입니다.", 405),
    CONFLICT("COMMON_409", "이미 존재하는 리소스입니다.", 409),
    INTERNAL_ERROR("COMMON_500", "서버 내부 오류가 발생했습니다.", 500);

    private final String code;
    private final String message;
    private final int status;

    CommonErrorCode(String code, String message, int status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String getCode() { return code; }
    @Override public String getMessage() { return message; }
    @Override public int getStatus() { return status; }
}
