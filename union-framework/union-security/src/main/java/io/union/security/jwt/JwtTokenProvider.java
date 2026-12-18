package io.union.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import io.union.core.error.CommonErrorCode;
import io.union.core.exception.UnionException;
import io.union.security.UnionSecurityProperties;
import io.union.security.user.UnionUser;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * JWT 발급/검증기. HMAC-SHA256 대칭키를 사용한다.
 */
public class JwtTokenProvider {

    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_ROLES = "roles";
    private static final String CLAIM_TYPE = "type";

    private final UnionSecurityProperties.Jwt props;
    private final SecretKey key;

    public JwtTokenProvider(UnionSecurityProperties.Jwt props) {
        this.props = props;
        this.key = Keys.hmacShaKeyFor(props.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public TokenPair issue(UnionUser user) {
        String access = build(user, "access", props.getAccessTokenExpiry().toSeconds());
        String refresh = build(user, "refresh", props.getRefreshTokenExpiry().toSeconds());
        return new TokenPair(access, refresh, props.getAccessTokenExpiry().toSeconds());
    }

    private String build(UnionUser user, String type, long ttlSeconds) {
        Instant now = Instant.now();
        return Jwts.builder()
                .setIssuer(props.getIssuer())
                .setSubject(user.id())
                .claim(CLAIM_USERNAME, user.username())
                .claim(CLAIM_ROLES, user.roles())
                .claim(CLAIM_TYPE, type)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /** 유효한 토큰이면 사용자 정보를 반환, 아니면 empty. */
    public Optional<UnionUser> parse(String token) {
        try {
            Claims claims = Jwts.parserBuilder().setSigningKey(key).requireIssuer(props.getIssuer())
                    .build().parseClaimsJws(token).getBody();
            @SuppressWarnings("unchecked")
            List<String> roles = claims.get(CLAIM_ROLES, List.class);
            return Optional.of(new UnionUser(claims.getSubject(), claims.get(CLAIM_USERNAME, String.class), roles));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** 리프레시 토큰으로 새 토큰 쌍을 발급한다. */
    public TokenPair refresh(String refreshToken) {
        Claims claims;
        try {
            claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(refreshToken).getBody();
        } catch (JwtException | IllegalArgumentException e) {
            throw new UnionException(CommonErrorCode.UNAUTHORIZED, "유효하지 않은 리프레시 토큰입니다.");
        }
        if (!"refresh".equals(claims.get(CLAIM_TYPE, String.class))) {
            throw new UnionException(CommonErrorCode.UNAUTHORIZED, "리프레시 토큰이 아닙니다.");
        }
        @SuppressWarnings("unchecked")
        List<String> roles = claims.get(CLAIM_ROLES, List.class);
        return issue(new UnionUser(claims.getSubject(), claims.get(CLAIM_USERNAME, String.class), roles));
    }
}
