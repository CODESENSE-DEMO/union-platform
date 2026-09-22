package io.union.web;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * union.web.* 설정.
 *
 * <pre>
 * union:
 *   web:
 *     trace-header: X-Trace-Id
 *     logging:
 *       enabled: true
 *       exclude-paths: [/actuator/**]
 *     response-wrapping:
 *       enabled: true
 *     cors:
 *       enabled: true
 *       allowed-origins: ["*"]
 * </pre>
 */
@ConfigurationProperties(prefix = "union.web")
public class UnionWebProperties {

    /** TraceId 를 주고받을 HTTP 헤더명 */
    private String traceHeader = "X-Trace-Id";
    private Logging logging = new Logging();
    private ResponseWrapping responseWrapping = new ResponseWrapping();
    private Cors cors = new Cors();

    public String getTraceHeader() { return traceHeader; }
    public void setTraceHeader(String traceHeader) { this.traceHeader = traceHeader; }
    public Logging getLogging() { return logging; }
    public void setLogging(Logging logging) { this.logging = logging; }
    public ResponseWrapping getResponseWrapping() { return responseWrapping; }
    public void setResponseWrapping(ResponseWrapping responseWrapping) { this.responseWrapping = responseWrapping; }
    public Cors getCors() { return cors; }
    public void setCors(Cors cors) { this.cors = cors; }

    public static class Logging {
        private boolean enabled = true;
        private List<String> excludePaths = List.of("/actuator/**", "/h2-console/**");
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public List<String> getExcludePaths() { return excludePaths; }
        public void setExcludePaths(List<String> excludePaths) { this.excludePaths = excludePaths; }
    }

    public static class ResponseWrapping {
        /** 컨트롤러 반환값을 ApiResponse 로 자동 래핑할지 여부 */
        private boolean enabled = true;
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
    }

    public static class Cors {
        private boolean enabled = true;
        private List<String> allowedOrigins = List.of("*");
        private List<String> allowedMethods = List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public List<String> getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
        public List<String> getAllowedMethods() { return allowedMethods; }
        public void setAllowedMethods(List<String> allowedMethods) { this.allowedMethods = allowedMethods; }
    }
}
