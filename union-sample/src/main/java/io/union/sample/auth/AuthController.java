package io.union.sample.auth;

import io.union.sample.member.Member;
import io.union.sample.member.MemberDto;
import io.union.sample.member.MemberService;
import io.union.security.jwt.JwtTokenProvider;
import io.union.security.jwt.TokenPair;
import io.union.security.user.UnionUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 가입 / 로그인 / 토큰 갱신. union.security.permit-all 에 의해 인증 없이 접근 가능. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}

    private final MemberService memberService;
    private final JwtTokenProvider tokenProvider;

    public AuthController(MemberService memberService, JwtTokenProvider tokenProvider) {
        this.memberService = memberService;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/signup")
    public MemberDto.Response signUp(@Valid @RequestBody MemberDto.SignUpRequest req) {
        return memberService.signUp(req);
    }

    @PostMapping("/login")
    public TokenPair login(@Valid @RequestBody LoginRequest req) {
        Member member = memberService.authenticate(req.email(), req.password());
        return tokenProvider.issue(new UnionUser(String.valueOf(member.getId()), member.getEmail(), List.of(member.getRole())));
    }

    @PostMapping("/refresh")
    public TokenPair refresh(@Valid @RequestBody RefreshRequest req) {
        return tokenProvider.refresh(req.refreshToken());
    }
}
