package io.union.web.advice;

import io.union.core.response.ApiResponse;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * @RestController 반환값을 자동으로 {@link ApiResponse} 로 감싼다.
 * 이미 ApiResponse/ResponseEntity 를 반환하거나 {@link RawResponse} 가 붙은 경우는 건너뛴다.
 */
@RestControllerAdvice
public class ApiResponseWrappingAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        if (returnType.hasMethodAnnotation(RawResponse.class)
                || returnType.getContainingClass().isAnnotationPresent(RawResponse.class)) {
            return false;
        }
        // 프레임워크 외부 패키지(actuator, springdoc 등)는 래핑하지 않는다.
        String pkg = returnType.getContainingClass().getPackageName();
        if (pkg.startsWith("org.springframework") || pkg.startsWith("org.springdoc")) {
            return false;
        }
        Class<?> type = returnType.getParameterType();
        return !ApiResponse.class.isAssignableFrom(type) && !type.getName().endsWith("ResponseEntity");
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        if (body instanceof ApiResponse<?>) {
            return body;
        }
        // String 은 StringHttpMessageConverter 가 먼저 잡아 ClassCastException 이 나므로 래핑하지 않는다.
        if (body instanceof String) {
            return body;
        }
        return ApiResponse.ok(body);
    }
}
