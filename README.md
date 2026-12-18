# union-platform

사내 표준 프레임워크 **Union Framework**와 그 위에서 만든 업무 PoC를 한 저장소로 묶은 Maven 멀티 모듈 저장소입니다.
루트에서 한 번 빌드하면 프레임워크가 먼저 설치되고, 이어서 두 앱이 빌드·테스트됩니다.

| 폴더 | 내용 | 원본 저장소 |
|------|------|-------------|
| `union-framework/` | `io.union:union-starter` — 응답 래핑, 전역 예외, TraceId, JPA Auditing, JWT 보안 자동 설정 | CODESENSE-DEMO/union-framework (`main`) |
| `customer-poc/` | 보험 고객 관리·동의·KYC·통계 REST API | CODESENSE-DEMO/customer-poc (`main`) |
| `retirement-poc/` | 노후(은퇴)설계 JSP 화면 + 시뮬레이션 API | CODESENSE-DEMO/retirement-poc (`feature/retirement-i18n`) |

세 저장소의 커밋 이력은 그대로 가져왔습니다(`git log -- <폴더>` 로 확인).

## 공통 기준

- Java 17 · Spring Boot 3.2.5 · `jakarta.*` — 세 모듈 모두 같은 라인입니다.
- 코딩 규칙은 `wiki-coding-convention`(NM·JV·FW·API·GIT)을 따릅니다. 앱은 `union-starter` 에만 의존합니다(FW-01).
- 루트 `pom.xml` 은 빌드 묶음용 집계 POM 입니다. 각 모듈은 자기 `spring-boot-starter-parent` 를 그대로 씁니다.

## 초기 구성

| 도구 | 버전 | 확인 |
|------|------|------|
| JDK | 17 (`JAVA_HOME` 설정) | `java -version` |
| Maven | 3.9.x | `mvn -v` 에 Java version 17 |
| Git | 최신 | `git --version` |

```bash
git clone https://github.com/CODESENSE-DEMO/union-platform.git
cd union-platform
mvn clean install        # 프레임워크 → customer-poc → retirement-poc 순서로 빌드 & 테스트
```

- 프레임워크를 `~/.m2` 에 따로 설치할 필요가 없습니다. 다른 저장소에서 쓰던 Boot 2.7 판 `union-starter` 가 `~/.m2` 에 있으면 이 빌드가 3.2.5 판으로 덮어씁니다.
- IDE: 루트 `pom.xml` 을 Maven 프로젝트로 열면 모든 모듈이 함께 잡힙니다. Lombok 플러그인과 *annotation processing* 을 켜고, 파일 인코딩은 UTF-8 로 둡니다.
- `.gitignore`: `target/`, IDE 설정, `graft/`(코드 그래프 캐시), `.coa/`(coa CLI 로컬 상태)는 커밋하지 않습니다.

## 실행

| 앱 | 명령 | 주소 |
|----|------|------|
| customer-poc | `java -jar customer-poc/target/customer-poc-0.0.1-SNAPSHOT.jar` | http://localhost:8080/ |
| retirement-poc | `java -jar retirement-poc/target/retirement-poc-0.0.1-SNAPSHOT.war` | http://localhost:8081/ |
| union-sample | `java -jar union-framework/union-sample/target/union-sample-1.0.0-SNAPSHOT.jar` | 프레임워크 사용 예제 |

환경 변수 `JWT_SECRET`(32바이트 이상, FW-08), `DB_USERNAME`/`DB_PASSWORD` 는 각 앱 README 를 참고하세요.

## 브랜치 규칙

`main` 직접 push 금지(GIT-02). 작업은 `feature/{이슈키}-{요약}` 브랜치에서 하고(GIT-01), 커밋 제목은 `{type}: {한국어 제목}` 형식입니다(GIT-03).
변경이 여러 모듈에 걸치면 한 브랜치·한 PR 로 묶습니다 — 모노레포로 합친 이유입니다.
