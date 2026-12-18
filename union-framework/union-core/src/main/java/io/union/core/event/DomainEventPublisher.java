package io.union.core.event;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.stereotype.Component;

/**
 * 도메인 이벤트 발행 헬퍼. 정적 접근이 가능해 도메인 객체 내부에서도 이벤트를 발행할 수 있다.
 *
 * <pre>
 * DomainEventPublisher.publish(new MemberRegisteredEvent(member.getId()));
 * </pre>
 */
@Component
public class DomainEventPublisher implements ApplicationEventPublisherAware {

    private static ApplicationEventPublisher publisher;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        DomainEventPublisher.publisher = applicationEventPublisher;
    }

    public static void publish(DomainEvent event) {
        if (publisher == null) {
            throw new IllegalStateException("ApplicationEventPublisher 가 아직 초기화되지 않았습니다.");
        }
        publisher.publishEvent(event);
    }
}
