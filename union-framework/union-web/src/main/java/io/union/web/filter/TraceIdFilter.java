package io.union.web.filter;

import io.union.core.context.UnionContext;
import io.union.web.UnionWebProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 요청마다 TraceId 를 부여한다. 클라이언트가 헤더로 전달하면 그대로 사용하고, 없으면 생성한다.
 * TraceId 는 {@link UnionContext} 와 MDC 에 저장되어 로그와 응답에 함께 노출된다.
 */
public class TraceIdFilter extends OncePerRequestFilter {

    private final UnionWebProperties properties;

    public TraceIdFilter(UnionWebProperties properties) {
        this.properties = properties;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = properties.getTraceHeader();
        String traceId = request.getHeader(header);
        if (!StringUtils.hasText(traceId)) {
            traceId = UnionContext.getOrCreateTraceId();
        } else {
            UnionContext.setTraceId(traceId);
        }
        MDC.put(UnionContext.TRACE_ID, traceId);
        response.setHeader(header, traceId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(UnionContext.TRACE_ID);
            UnionContext.clear();
        }
    }
}
