package io.union.security.filter;

import io.union.core.context.UnionContext;
import io.union.security.UnionSecurityProperties;
import io.union.security.jwt.JwtTokenProvider;
import io.union.security.user.UnionUser;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Authorization 헤더의 Bearer 토큰을 검증해 SecurityContext 와 UnionContext 에 사용자를 심는다.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final UnionSecurityProperties.Jwt props;

    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UnionSecurityProperties.Jwt props) {
        this.tokenProvider = tokenProvider;
        this.props = props;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(props.getHeader());
        if (header != null && header.startsWith(props.getPrefix())) {
            String token = header.substring(props.getPrefix().length()).trim();
            tokenProvider.parse(token).ifPresent(user -> authenticate(user, request));
        }
        chain.doFilter(request, response);
    }

    private void authenticate(UnionUser user, HttpServletRequest request) {
        List<SimpleGrantedAuthority> authorities = user.roles() == null ? List.of()
                : user.roles().stream().map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);
        UnionContext.setUserId(user.id());
    }
}
