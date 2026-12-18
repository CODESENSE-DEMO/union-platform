package io.union.core.event;

import io.union.core.util.IdGenerator;

import java.time.LocalDateTime;

/**
 * 도메인 이벤트 기반 클래스. 발생 시각과 이벤트 ID 를 자동으로 가진다.
 */
public abstract class DomainEvent {

    private final String eventId = IdGenerator.uuid();
    private final LocalDateTime occurredAt = LocalDateTime.now();

    public String getEventId() { return eventId; }
    public LocalDateTime getOccurredAt() { return occurredAt; }

    /** 이벤트 유형 (기본값: 클래스 단순명) */
    public String getEventType() {
        return getClass().getSimpleName();
    }
}
