package io.union.sample.member;

import io.union.core.event.DomainEventPublisher;
import io.union.core.response.PageResponse;
import io.union.core.util.Assert;
import io.union.data.support.PageResponses;
import io.union.data.support.RepositorySupport;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public MemberDto.Response signUp(MemberDto.SignUpRequest req) {
        Assert.isTrue(!memberRepository.existsByEmail(req.email()), MemberErrorCode.DUPLICATE_EMAIL);
        Member member = memberRepository.save(
                new Member(req.email(), req.name(), passwordEncoder.encode(req.password()), "USER"));
        DomainEventPublisher.publish(new MemberRegisteredEvent(member.getId(), member.getEmail()));
        return MemberDto.Response.from(member);
    }

    public MemberDto.Response get(Long id) {
        return MemberDto.Response.from(RepositorySupport.getOrThrow(memberRepository, id, "Member"));
    }

    public PageResponse<MemberDto.Response> list(Pageable pageable) {
        return PageResponses.from(memberRepository.findAll(pageable)).map(MemberDto.Response::from);
    }

    @Transactional
    public MemberDto.Response update(Long id, MemberDto.UpdateRequest req) {
        Member member = RepositorySupport.getOrThrow(memberRepository, id, "Member");
        member.changeName(req.name());
        return MemberDto.Response.from(member);
    }

    @Transactional
    public void delete(Long id) {
        RepositorySupport.getOrThrow(memberRepository, id, "Member").delete();
    }

    public Member authenticate(String email, String rawPassword) {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new io.union.core.exception.BusinessException(MemberErrorCode.INVALID_CREDENTIALS));
        Assert.isTrue(passwordEncoder.matches(rawPassword, member.getPassword()), MemberErrorCode.INVALID_CREDENTIALS);
        return member;
    }
}
