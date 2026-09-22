package io.union.core.util;

import java.security.SecureRandom;
import java.util.UUID;

/** 각종 식별자 생성 유틸리티. */
public final class IdGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private IdGenerator() {}

    /** 하이픈 없는 UUID (32자) */
    public static String uuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /** 로그 추적용 짧은 ID (16자) */
    public static String traceId() {
        return uuid().substring(0, 16);
    }

    /** 대문자+숫자 랜덤 코드 (쿠폰, 인증코드 등) */
    public static String randomCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }
}
