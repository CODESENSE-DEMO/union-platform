package io.union.core.error;

/**
 * 에러 코드 계약. 각 도메인/모듈은 이 인터페이스를 구현한 enum 을 정의한다.
 */
public interface ErrorCode {

    /** 응답에 노출되는 코드 (예: "USER_NOT_FOUND") */
    String getCode();

    /** 사용자에게 보여줄 기본 메시지 */
    String getMessage();

    /** HTTP 상태 코드 */
    int getStatus();
}
