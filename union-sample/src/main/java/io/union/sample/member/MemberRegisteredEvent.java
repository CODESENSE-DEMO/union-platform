package io.union.sample.member;

import io.union.core.event.DomainEvent;

/** 회원 가입 완료 이벤트. */
public class MemberRegisteredEvent extends DomainEvent {
    private final Long memberId;
    private final String email;

    public MemberRegisteredEvent(Long memberId, String email) {
        this.memberId = memberId;
        this.email = email;
    }

    public Long getMemberId() { return memberId; }
    public String getEmail() { return email; }
}
