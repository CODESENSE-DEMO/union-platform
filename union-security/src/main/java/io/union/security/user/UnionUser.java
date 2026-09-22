package io.union.security.user;

import java.util.List;

/**
 * 프레임워크가 인식하는 인증된 사용자. 애플리케이션의 사용자 엔티티와 분리된 경량 표현이다.
 */
public record UnionUser(String id, String username, List<String> roles) {

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }
}
