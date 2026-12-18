# retirement-poc 코드 컨벤션

이 문서는 retirement-poc 프로젝트의 Java 코드 컨벤션을 정의합니다.
Git 브랜치/커밋 규칙, 패키지 구조, Java 네이밍, 레이어 규칙은
사내 표준 **[wiki-coding-convention](https://wiki.unionplace.local/coding-convention)** 을 따릅니다.

---

## 1. 패키지 구조

- 패키지는 모두 **소문자**, **단수형**을 사용합니다.
- 회사 도메인 역순으로 시작합니다.

```
com.unionplace
├── RetirementPocApplication.java          # Spring Boot 진입점
├── api/retirement/
│   └── RetirementPlanController.java      # REST API 컨트롤러
├── view/
│   └── RetirementViewController.java      # JSP 화면 라우팅
└── retirement/plan/
    ├── spec/
    │   ├── RetirementPlanRequest.java     # 요청 DTO
    │   ├── RetirementPlanResponse.java    # 응답 DTO
    │   ├── RetirementPlanService.java     # 서비스 인터페이스
    │   └── RetirementPlanErrorCode.java   # 도메인 에러 코드
    └── impl/
        └── RetirementPlanServiceImpl.java # 서비스 구현체
```

**규칙:**

- `api/` — REST API 컨트롤러
- `view/` — JSP 화면 라우팅 (`@Controller`)
- `spec/` — 인터페이스, DTO, 에러 코드 등 계약 정의
- `impl/` — `spec/` 구현체

---

## 2. Java 네이밍 규칙

### 2.1 클래스 / 인터페이스

- **PascalCase** 사용
- 역할 접미사를 일관되게 사용: `Controller`, `Service`, `Repository`, `Config`, `Request`, `Response`
- 인터페이스에 `I` 접두사를 붙이는 것을 **금지**합니다.

```java
// 좋은 예
public class RetirementPlanController { ... }
public interface RetirementPlanService { ... }
public class RetirementPlanServiceImpl implements RetirementPlanService { ... }

// 나쁜 예
public class RetirementPlanCtrl { ... }      // 접미사 불일치
public interface IRetirementPlanService { }   // I 접두사 금지
```

### 2.2 메서드

- **camelCase**, 동사로 시작
- boolean 반환 메서드는 `is`/`has`/`can`으로 시작

```java
public RetirementPlanResponse simulate(RetirementPlanRequest request) { ... }
public boolean isArLinked() { ... }
```

### 2.3 변수

- **camelCase** 사용
- 한 글자 변수는 반복문 인덱스(`i`, `j`)와 람다의 명백한 파라미터 외에는 금지
- 컬렉션 변수는 복수형으로 짓습니다

### 2.4 상수

- **UPPER_SNAKE_CASE** 사용
- 매직 넘버·매직 스트링을 코드에 직접 쓰는 것을 금지

```java
private static final int MONTHS_PER_YEAR = 12;
private static final double PERCENT = 100.0;
```

---

## 3. 코드 스타일

### 3.1 들여쓰기

- **4칸 공백**을 표준으로 합니다.
- Java 파일 전체에서 일관되게 적용합니다.

```java
public class Example {
    private String name;           // 4칸

    public void doSomething() {
        if (condition) {           // 8칸 (중첩 +4)
            doMore();              // 12칸 (중첩 +8)
        }
    }
}
```

### 3.2 주석

#### Javadoc (`/** ... */`)

- 클래스, 인터페이스, public 메서드에 필수 작성
- 한국어 사용
- 복잡한 계산식은 `<ul>`, `<li>`로 설명

```java
/**
 * 은퇴설계 시뮬레이션.
 * <ul>
 *   <li>필요자금 = 월간필요금액 × (1+물가상승률)^준비기간 × 12 × 은퇴기간</li>
 *   <li>준비자금 = 금융자산 × (1+기대수익률)^준비기간 + 연금 월수령액 × 12 × 은퇴기간</li>
 * </ul>
 * ponytail: 향후 연도별 현금흐름 모델로 교체 예정.
 */
@Service
public class RetirementPlanServiceImpl implements RetirementPlanService { ... }
```

#### 필드 / 메서드 inline 주석 (`//`)

- 한 줄 설명은 `//` 사용
- 필드 위에는 `/** ... */` 주석 대신 `//` 또는 javadoc 사용

```java
/** 은퇴 후 월간필요금액(현재가치) */
private Long monthlyRequiredAmount;
```

#### ponytail 주석

- 향후 개선이 필요한 코드에는 `ponytail:` 접두사 주석으로 표시

```java
// ponytail: 연도별 현금흐름 모델로 교체 필요
```

### 3.3 Import 순서

1. 프로젝트 내부 import (`com.unionplace.*`)
2. 외부 라이브러리 import (Lombok → Spring → javax.validation → 기타)
3. 정적 import (`static`)

```java
package com.unionplace.api.retirement;

// 1. 프로젝트 내부
import com.unionplace.retirement.plan.spec.RetirementPlanRequest;
import com.unionplace.retirement.plan.spec.RetirementPlanResponse;
import com.unionplace.retirement.plan.spec.RetirementPlanService;

// 2. 외부 라이브러리
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
```

### 3.4 빈 줄

- 메서드 간 **1개 빈 줄**
- 관련 로직 블록 간 **1개 빈 줄**
- import 블록 간 **1개 빈 줄**

---

## 4. 레이어 규칙

### 4.1 의존 방향

의존은 항상 아래 방향으로만 흐릅니다.

```
Controller  →  Service  →  Repository (없으면 생략)
 (web)       (비즈니스)      (영속성)
```

- Repository가 Service를 호출하는 것을 **금지**
- Controller가 Repository를 직접 호출하는 것을 **금지**

### 4.2 Controller

- 요청 검증, Service 호출, 응답 변환만 담당
- 비즈니스 로직, 계산, 분기 조건을 포함하지 않음
- `@RestController` + `@RequestMapping` 사용
- 생성자 주입: `@RequiredArgsConstructor` + `final` 필드

```java
@RestController
@RequestMapping("/api/v1/retirement-plans")
@RequiredArgsConstructor
public class RetirementPlanController {

    private final RetirementPlanService retirementPlanService;

    @PostMapping("/simulations")
    public RetirementPlanResponse simulate(@Valid @RequestBody RetirementPlanRequest request) {
        return retirementPlanService.simulate(request);
    }
}
```

### 4.3 Service

- 비즈니스 로직, 계산, 도메인 검증 담당
- `@Service` 사용
- 생성자 주입: `@RequiredArgsConstructor` + `final` 필드
- `@Transactional`은 Service 레이어에만 선언

### 4.4 DTO

- Entity를 API 응답으로 직접 노출하는 것을 **금지**
- 요청/응답은 각각 `Request`/`Response` 클래스로 분리

---

## 5. Lombok 사용 기준

| 애너테이션 | 기준 |
|------------|------|
| `@Getter` | 허용 (표준) |
| `@RequiredArgsConstructor` | 허용 (표준, 생성자 주입) |
| `@Builder` | 허용 — 필드 4개 이상 객체 생성 시 권장 |
| `@AllArgsConstructor` | 허용 (DTO 빌더용) |
| `@NoArgsConstructor` | 허용 (DTO용) |
| `@Setter` | Entity에는 금지. 상태 변경은 의도가 드러나는 메서드로 작성 |
| `@Data`, `@ToString` (Entity) | 금지 — 연관관계 순환 참조 및 무분별한 setter 노출 |

---

## 6. 에러 코드 규칙

### 6.1 구조

- 도메인별 에러 코드는 `enum`으로 정의
- `io.union.core.error.ErrorCode` 인터페이스 구현
- 패키지: `spec/` 하위에 배치

```java
public enum RetirementPlanErrorCode implements ErrorCode {

    INVALID_RETIREMENT_AGE("RETIREMENT_001", "은퇴연령은 현재연령보다 커야 합니다.", 400),
    INVALID_LIFE_EXPECTANCY("RETIREMENT_002", "기대수명은 은퇴연령보다 커야 합니다.", 400);

    private final String code;
    private final String message;
    private final int status;

    RetirementPlanErrorCode(String code, String message, int status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    @Override public String getCode() { return code; }
    @Override public String getMessage() { return message; }
    @Override public int getStatus() { return status; }
}
```

### 6.2 네이밍

- 에러 코드명: `INVALID_` + 상황 설명 (대문자, snake_case 아님)
- 코드 값: `{DOMAIN}_NNN` 형식 (예: `RETIREMENT_001`)
- HTTP 상태: 도메인 오류는 `400`, 서버 오류는 `500`

### 6.3 검증

- 도메인 검증은 `io.union.core.util.Assert` 사용
- 필드 검증은 `javax.validation` 애너테이션 사용

```java
Assert.isTrue(request.getRetirementAge() > request.getCurrentAge(),
        RetirementPlanErrorCode.INVALID_RETIREMENT_AGE);
```

---

## 7. 검증 (Validation) 규칙

### 7.1 DTO 필드 검증

- `@NotNull`, `@Min`, `@Max`, `@DecimalMin`, `@DecimalMax`, `@PositiveOrZero` 사용
- `message` 속성에 한국어 오류 메시지 포함

```java
@NotNull(message = "현재연령은 필수입니다.")
@Min(value = 19, message = "현재연령은 19세 이상이어야 합니다.")
@Max(value = 100, message = "현재연령은 100세 이하여야 합니다.")
private Integer currentAge;
```

### 7.2 Controller 진입점

- `@Valid` 애너테이션으로 DTO 검증 활성화

```java
public RetirementPlanResponse simulate(@Valid @RequestBody RetirementPlanRequest request) { ... }
```

---

## 8. 테스트 규칙

### 8.1 테스트 클래스 위치

- `src/test/java/` 아래 동일한 패키지 구조 유지

```
src/test/java/com/unionplace/
└── RetirementApiTests.java
```

### 8.2 테스트 네이밍

- **메서드명**: 한국어, 동사형 서술
- 형식: `{조건}_{행동}_{예상결과}`

```java
@Test
void result_ko_메시지번들을_코드로_조회한다() { ... }

@Test
void 화면은_비로그인으로_JSP로_포워드된다() { ... }

@Test
void 시뮬레이션은_ApiResponse로_래핑된다() { ... }

@Test
void 연령_규칙_위반은_도메인_에러코드() { ... }

@Test
void 검증_실패는_필드오류_목록을_포함한다() { ... }
```

### 8.3 테스트 프레임워크

- `@SpringBootTest` + `@AutoConfigureMockMvc` 사용
- `MockMvc`로 HTTP 요청/응답 검증
- `MessageSource`로 메시지 번들 검증

### 8.4 테스트 데이터

- 유효한 요청 본문은 상수 필드로 정의

```java
private static final String VALID_BODY = "{\"currentAge\":40,\"retirementAge\":60,...}";
```

---

## 9. Git 규칙

사내 표준 **[wiki-coding-convention 05장](https://wiki.unionplace.local/coding-convention/05-git)** 을 따릅니다.

### 9.1 브랜치 네이밍

| 브랜치 | 형식 | 예시 |
|--------|------|------|
| 기능 개발 | `feature/{이슈키}-{요약}` | `feature/COA-231-kb-lazy-build` |
| 버그 수정 | `fix/{이슈키}-{요약}` | `fix/COA-240-validation-error` |
| 배포 준비 | `release/{버전}` | `release/1.4.0` |
| 운영 긴급 | `hotfix/{이슈키}-{요약}` | `hotfix/COA-250-jwt-expiry` |

### 9.2 커밋 메시지

```
{type}: {제목 — 한국어, 50자 이내, 마침표 없음}

{본문 — 선택. 무엇을/왜 중심으로 작성}

{이슈키}
```

**type:** `feat`, `fix`, `refactor`, `test`, `docs`, `chore`

```
feat: KB 폐기 미리보기 API 추가

TTL 일수를 파라미터로 받아 폐기 예정 KB 목록을 dry-run으로 반환한다.
실제 삭제는 기존 lifecycle beat 잡에서만 수행하도록 분리.

COA-247
```

### 9.3 커밋 단위

- 하나의 커밋은 하나의 논리적 변경만 담는다
- 기능 변경과 대규모 포매팅을 한 커밋에 섞지 않는다

---

## 10. JSP / 프론트엔드 규칙

### 10.1 파일 구조

```
src/main/webapp/WEB-INF/views/
├── common/
│   ├── header.jspf          # 공통 헤더 (JSTL + Spring taglib)
│   └── footer.jspf          # 공통 푸터 (모달 + app.js)
├── retirement/
│   ├── intro.jsp            # 노후설계 소개
│   └── plan.jsp             # 은퇴설계 입력·결과
└── arlink/
    └── complete.jsp         # AR회원 연동완료
```

### 10.2 include 파일

- `.jspf` 확장자: JSP Fragment (공통 조각)
- `<%@ include file="..." %>`로 정적 포함

### 10.3 메시지 번들

- 화면 문구는 `<spring:message code="10000"/>` 형식
- 실제 값은 `messages/result_ko.properties` 에서 로드
- i18n 미등록 키는 `TODO(lingua)` 주석으로 표시

```jsp
<%-- TODO(lingua): (세) --%>
```

### 10.4 JavaScript

- 전역 네임스페이스 패턴: `var App = (function () { ... })();`
- 공개 메서드만 `return` 으로 노출
- AR 연동 상태는 `sessionStorage` 로 관리 (서버 인증 아님)

---

## 11. 설정 파일 규칙

### 11.1 application.yml

- Spring Boot 설정 + union-starter 설정 분리 주석 사용
- 민감 정보 (비밀번호, JWT 시크릿)는 환경 변수로 주입

```yaml
union:
  security:
    jwt:
      secret: ${JWT_SECRET:change-me-in-production-32bytes-or-more}
```

### 11.2 pom.xml

- 의존성 위에 설명 주석 필수
- `union-starter` 직접 선언 금지 (FW-01)

---

## 12. 코드 리뷰 체크리스트

| 항목 | 확인 |
|------|------|
| 패키지 구조가 규칙을 따르는가? | □ |
| 클래스/메서드/변수 네이밍이 규칙을 따르는가? | □ |
| 들여쓰기가 4칸 공백인가? | □ |
| Lombok 사용이 기준을 따르는가? (`@Setter` 금지 등) | □ |
| Controller가 얇은가? (비즈니스 로직 없음) | □ |
| DTO가 Entity를 직접 노출하지 않는가? | □ |
| 에러 코드가 `ErrorCode` 인터페이스를 구현하는가? | □ |
| 검증은 `@Valid` + DTO 애너테이션으로 처리하는가? | □ |
| 테스트 메서드명이 한국어 동사형인가? | □ |
| 주석이 한국어로 작성되었는가? | □ |
| 매직 넘버/스트링이 상수로 분리되었는가? | □ |
| `ponytail:` 주석이 필요한 곳에 붙었는가? | □ |
