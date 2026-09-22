package io.union.sample.member;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public final class MemberDto {

    private MemberDto() {}

    public record SignUpRequest(
            @NotBlank @Email String email,
            @NotBlank @Size(min = 2, max = 50) String name,
            @NotBlank @Size(min = 4, max = 100) String password
    ) {}

    public record UpdateRequest(@NotBlank @Size(min = 2, max = 50) String name) {}

    public record Response(Long id, String email, String name, String role,
                           LocalDateTime createdAt, String createdBy, LocalDateTime updatedAt) {
        public static Response from(Member m) {
            return new Response(m.getId(), m.getEmail(), m.getName(), m.getRole(),
                    m.getCreatedAt(), m.getCreatedBy(), m.getUpdatedAt());
        }
    }
}
