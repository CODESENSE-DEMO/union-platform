package io.union.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.List;

/**
 * union.security.* 설정.
 *
 * <pre>
 * union:
 *   security:
 *     enabled: true
 *     jwt:
 *       secret: (32바이트 이상 문자열)
 *       access-token-expiry: 1h
 *       refresh-token-expiry: 14d
 *     permit-all: [/api/auth/**, /h2-console/**]
 * </pre>
 */
@ConfigurationProperties(prefix = "union.security")
public class UnionSecurityProperties {

    private boolean enabled = true;
    private Jwt jwt = new Jwt();
    /** 인증 없이 접근 가능한 경로 패턴 */
    private List<String> permitAll = List.of("/api/auth/**", "/h2-console/**", "/actuator/health", "/error");

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Jwt getJwt() { return jwt; }
    public void setJwt(Jwt jwt) { this.jwt = jwt; }
    public List<String> getPermitAll() { return permitAll; }
    public void setPermitAll(List<String> permitAll) { this.permitAll = permitAll; }

    public static class Jwt {
        private String secret = "union-framework-default-secret-key-change-me-in-production!!";
        private String issuer = "union-framework";
        private Duration accessTokenExpiry = Duration.ofHours(1);
        private Duration refreshTokenExpiry = Duration.ofDays(14);
        private String header = "Authorization";
        private String prefix = "Bearer ";

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public String getIssuer() { return issuer; }
        public void setIssuer(String issuer) { this.issuer = issuer; }
        public Duration getAccessTokenExpiry() { return accessTokenExpiry; }
        public void setAccessTokenExpiry(Duration accessTokenExpiry) { this.accessTokenExpiry = accessTokenExpiry; }
        public Duration getRefreshTokenExpiry() { return refreshTokenExpiry; }
        public void setRefreshTokenExpiry(Duration refreshTokenExpiry) { this.refreshTokenExpiry = refreshTokenExpiry; }
        public String getHeader() { return header; }
        public void setHeader(String header) { this.header = header; }
        public String getPrefix() { return prefix; }
        public void setPrefix(String prefix) { this.prefix = prefix; }
    }
}
