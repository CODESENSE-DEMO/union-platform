# Union Framework

Spring Boot 3.2 기반 사내 표준 애플리케이션 프레임워크 (데모/시연용).
스타터 하나만 추가하면 **표준 응답 포맷, 예외 처리, 추적 ID, 요청 로깅, JPA Auditing, JWT 인증**이 자동으로 구성됩니다.

## 모듈 구성

| 모듈 | 역할 |
|------|------|
| `union-core` | `ApiResponse`, `PageResponse`, `ErrorCode`/`CommonErrorCode`, `UnionException` 계열, `UnionContext`(ThreadLocal), `Assert`, `IdGenerator`, `DomainEvent`/`DomainEventPublisher` |
| `union-web` | `TraceIdFilter`(X-Trace-Id + MDC), `RequestLoggingFilter`, `GlobalExceptionHandler`, 컨트롤러 반환값 자동 `ApiResponse` 래핑, CORS |
| `union-data` | `BaseEntity`(생성/수정 일시·작성자 자동 기록), `SoftDeletableEntity`, `UnionAuditorAware`, `PageResponses`, `RepositorySupport` |
| `union-security` | `JwtTokenProvider`(access/refresh), `JwtAuthenticationFilter`, Stateless `SecurityFilterChain`, `@CurrentUser`, `@PreAuthorize` 지원 |
| `union-starter` | 위 모듈을 한 번에 가져오는 스타터 |
| `union-sample` | 프레임워크 사용 예제 — 회원 CRUD + JWT 로그인 (H2 in-memory) |

## 빌드 & 실행

```bash
# JDK 17 필요
mvn clean install
java -jar union-sample/target/union-sample-1.0.0-SNAPSHOT.jar
```

> 8080 포트가 사용 중이면 `--server.port=18080` 옵션을 붙이면 됩니다.

기본 데모 계정 (기동 시 자동 생성)

| 이메일 | 비밀번호 | 권한 |
|--------|----------|------|
| admin@union.io | admin1234 | ADMIN |
| user@union.io | user1234 | USER |

H2 콘솔: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:union`, 사용자 `sa`)

## 시연 시나리오

`union-sample/src/main/resources/demo.http` 에 IntelliJ HTTP Client 용 요청이 준비되어 있습니다. curl 기준:

```bash
# 1. 회원 가입 → ApiResponse 로 래핑된 응답 + X-Trace-Id 헤더
curl -X POST localhost:8080/api/auth/signup -H 'Content-Type: application/json' \
  -d '{"email":"demo@union.io","name":"데모유저","password":"demo1234"}'

# 2. 로그인 → accessToken / refreshToken 발급
curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"admin@union.io","password":"admin1234"}'

# 3. 내 정보 (@CurrentUser 주입)
curl localhost:8080/api/members/me -H "Authorization: Bearer <accessToken>"

# 4. 페이징 목록
curl "localhost:8080/api/members?page=0&size=5" -H "Authorization: Bearer <accessToken>"

# 5. 검증 실패 → 400 + 필드별 오류 목록
curl -X POST localhost:8080/api/auth/signup -H 'Content-Type: application/json' \
  -d '{"email":"bad","name":"a","password":"1"}'

# 6. 인증 없음 → 401 / USER 권한으로 DELETE → 403 / 없는 회원 → 404
curl localhost:8080/api/members/1
```

### 응답 포맷

```json
{
  "success": true,
  "code": "OK",
  "message": "성공",
  "data": { "id": 1, "email": "admin@union.io", "name": "관리자", "role": "ADMIN" },
  "traceId": "8cb73d6623ac4770",
  "timestamp": "2026-09-22T09:25:47.403"
}
```

실패 시 `success=false`, `code` 에 에러 코드(`COMMON_404`, `MEMBER_001` 등)가 들어가고, 검증 실패는 `errors` 배열에 필드 단위 오류가 담깁니다.
같은 `traceId` 가 응답 헤더 `X-Trace-Id` 와 서버 로그의 `[traceId]` 에 함께 찍혀 요청 추적이 가능합니다.

## 애플리케이션에서 사용하는 법

```xml
<dependency>
    <groupId>io.union</groupId>
    <artifactId>union-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

1. **에러 코드 정의** — `ErrorCode` 를 구현한 enum 을 만들고 `BusinessException` 또는 `Assert` 로 던집니다.
   ```java
   Assert.isTrue(!repo.existsByEmail(email), MemberErrorCode.DUPLICATE_EMAIL);
   ```
2. **엔티티** — `BaseEntity` 또는 `SoftDeletableEntity` 를 상속하면 생성/수정 정보가 자동 기록됩니다.
3. **컨트롤러** — DTO 를 그대로 반환하면 `ApiResponse` 로 자동 래핑됩니다. 래핑을 끄려면 `@RawResponse`.
4. **인증** — `JwtTokenProvider.issue(new UnionUser(id, username, roles))` 로 토큰을 발급하고, 컨트롤러에서 `@CurrentUser UnionUser user` 로 받습니다.
5. **도메인 이벤트** — `DomainEvent` 를 상속한 이벤트를 `DomainEventPublisher.publish(...)` 로 발행하고 `@TransactionalEventListener` 로 수신합니다.

## 설정 (application.yml)

```yaml
union:
  web:
    trace-header: X-Trace-Id          # 추적 ID 헤더명
    logging:
      enabled: true
      exclude-paths: [/actuator/**]   # 로깅 제외 경로
    response-wrapping:
      enabled: true                   # ApiResponse 자동 래핑
    cors:
      enabled: true
      allowed-origins: ["*"]
  security:
    enabled: true                     # false 면 Security 자동 설정을 통째로 끔
    jwt:
      secret: (32바이트 이상)
      access-token-expiry: 1h
      refresh-token-expiry: 14d
    permit-all: [/api/auth/**, /h2-console/**]
```

각 자동 설정은 `@ConditionalOnMissingBean` 이므로 애플리케이션에서 같은 타입의 빈을 정의하면 프레임워크 기본값을 덮어쓸 수 있습니다.
