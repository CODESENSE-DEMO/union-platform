package io.union.core.context;

import io.union.core.util.IdGenerator;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 요청 단위 컨텍스트 (ThreadLocal). TraceId, 현재 사용자 ID 등 요청 범위 정보를 보관한다.
 * 웹 계층 필터가 요청 시작 시 초기화하고 종료 시 반드시 {@link #clear()} 한다.
 */
public final class UnionContext {

    public static final String TRACE_ID = "traceId";
    public static final String USER_ID = "userId";

    private static final ThreadLocal<Map<String, Object>> HOLDER = ThreadLocal.withInitial(HashMap::new);

    private UnionContext() {}

    public static void put(String key, Object value) {
        HOLDER.get().put(key, value);
    }

    @SuppressWarnings("unchecked")
    public static <T> Optional<T> get(String key) {
        return Optional.ofNullable((T) HOLDER.get().get(key));
    }

    public static String getTraceId() {
        return UnionContext.<String>get(TRACE_ID).orElse(null);
    }

    public static String getOrCreateTraceId() {
        String traceId = getTraceId();
        if (traceId == null) {
            traceId = IdGenerator.traceId();
            put(TRACE_ID, traceId);
        }
        return traceId;
    }

    public static void setTraceId(String traceId) {
        put(TRACE_ID, traceId);
    }

    public static Optional<String> getUserId() {
        return get(USER_ID);
    }

    public static void setUserId(String userId) {
        put(USER_ID, userId);
    }

    public static void clear() {
        HOLDER.remove();
    }
}
