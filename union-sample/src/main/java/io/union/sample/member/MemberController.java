package io.union.sample.member;

import io.union.core.response.PageResponse;
import io.union.security.annotation.CurrentUser;
import io.union.security.user.UnionUser;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 회원 API. 반환값은 프레임워크가 자동으로 ApiResponse 로 감싼다.
 */
@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/me")
    public MemberDto.Response me(@CurrentUser UnionUser user) {
        return memberService.get(Long.valueOf(user.id()));
    }

    @GetMapping("/{id}")
    public MemberDto.Response get(@PathVariable Long id) {
        return memberService.get(id);
    }

    @GetMapping
    public PageResponse<MemberDto.Response> list(@PageableDefault(size = 10) Pageable pageable) {
        return memberService.list(pageable);
    }

    @PutMapping("/{id}")
    public MemberDto.Response update(@PathVariable Long id, @Valid @RequestBody MemberDto.UpdateRequest req) {
        return memberService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        memberService.delete(id);
    }
}
