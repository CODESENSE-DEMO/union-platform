package io.union.security.jwt;

/** 액세스/리프레시 토큰 쌍. */
public record TokenPair(String accessToken, String refreshToken, long accessTokenExpiresInSeconds) {
}
