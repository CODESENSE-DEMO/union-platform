package io.union.core.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.union.core.context.UnionContext;
import io.union.core.error.ErrorCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Union Framework 표준 API 응답 포맷.
 *
 * <pre>
 * {
 *   "success": true,
 *   "code": "OK",
 *   "message": "성공",
 *   "data": { ... },
 *   "traceId": "...",
 *   "timestamp": "2026-09-22T10:00:00"
 * }
 * </pre>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ApiResponse<T> {

    private final boolean success;
    private final String code;
    private final String message;
    private final T data;
    private final List<FieldError> errors;
    private final String traceId;
    private final LocalDateTime timestamp;

    private ApiResponse(boolean success, String code, String message, T data, List<FieldError> errors) {
        this.success = success;
        this.code = code;
        this.message = message;
        this.data = data;
        this.errors = errors;
        this.traceId = UnionContext.getTraceId();
        this.timestamp = LocalDateTime.now();
    }

    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(true, "OK", "성공", null, null);
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "OK", "성공", data, null);
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<>(true, "OK", message, data, null);
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode) {
        return new ApiResponse<>(false, errorCode.getCode(), errorCode.getMessage(), null, null);
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String message) {
        return new ApiResponse<>(false, errorCode.getCode(), message, null, null);
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode, List<FieldError> errors) {
        return new ApiResponse<>(false, errorCode.getCode(), errorCode.getMessage(), null, errors);
    }

    public boolean isSuccess() { return success; }
    public String getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public List<FieldError> getErrors() { return errors; }
    public String getTraceId() { return traceId; }
    public LocalDateTime getTimestamp() { return timestamp; }

    /** 입력값 검증 실패 시 필드 단위 오류 정보 */
    public record FieldError(String field, Object rejectedValue, String reason) {
        public static FieldError of(String field, Object rejectedValue, String reason) {
            return new FieldError(field, rejectedValue, reason);
        }
    }
}
