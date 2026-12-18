package io.union.sample.member;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/** 가입 이벤트를 받아 환영 메일 발송 등을 시뮬레이션한다. */
@Component
public class MemberEventListener {

    private static final Logger log = LoggerFactory.getLogger(MemberEventListener.class);

    @TransactionalEventListener
    public void onRegistered(MemberRegisteredEvent event) {
        log.info("[이벤트] 회원 가입 완료 - id={}, email={}, eventId={}",
                event.getMemberId(), event.getEmail(), event.getEventId());
    }
}
