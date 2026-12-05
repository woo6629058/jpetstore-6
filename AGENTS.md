# JPetStore-6 Agent Guide

이 문서는 JPetStore-6 저장소에서 작업하는 에이전트가 따라야 하는 규칙입니다. 저장소의 일반 협업 규칙은 `CONTRIBUTING.md`를 함께 참고합니다.

## 1. 사용자와의 협업

- 코드나 설정 파일을 수정하기 전에 변경 목적, 대상 파일, 수정 범위를 먼저 알립니다.
- 사용자가 승인한 범위만 수정하고, 범위 밖 변경이 필요하면 다시 설명하고 확인받습니다.
- 기존 작업과 무관한 수정, 스테이징된 파일, untracked 파일은 사용자 작업으로 간주하고 보존합니다.
- 명시적인 요청 없이 `./mvnw clean verify`, `./mvnw test`, `./mvnw cargo:run -P tomcat9` 등의 Maven 명령을 실행하지 않습니다.
- 스테이징, 커밋, 푸시, PR 생성은 사용자가 요청한 경우에만 실행합니다.
- 작업 완료 시 변경한 파일, 검증한 항목, 사용자가 직접 확인할 항목을 구분해 안내합니다.

## 2. 프로젝트 환경

- Java 17 (코드 대상 버전), 빌드는 JDK 21
- Spring MVC 5.3 (Spring Boot 아님)
- MyBatis 3.5, MyBatis-Spring
- JSP, JSTL
- MySQL 8
- HSQLDB 내장 DB (단위 테스트)
- Maven Wrapper, Tomcat 9 (Cargo)
- JUnit 5, Mockito, AssertJ, Selenide (ScreenTransitionIT)
- Claude API `claude-haiku-5-5` (AI 초안 생성, 서술형 채점)

배포: `master`에 반영되면 `.github/workflows/deploy.yaml`이 EC2 서버(AWS, 서울)를 최신 `master`로 다시 빌드·재시작합니다. 서버 접속 정보는 저장소 Secrets(`EC2_HOST`, `EC2_SSH_KEY`)로만 관리합니다.

## 3. Java, Spring, MyBatis 규칙

- 클래스는 PascalCase, 메서드와 변수는 camelCase, 상수는 UPPER_SNAKE_CASE를 사용합니다.
- 새로 만드는 클래스는 생성자 주입을 사용합니다. 기존 Controller처럼 필드 주입을 쓰는 클래스는 해당 클래스의 기존 방식을 유지합니다.
- Java 17 기준으로 작성합니다.
- 계층 구조를 지킵니다.
  - Controller: `web/controllers`. 요청 처리, 입력 검증, 세션 확인, View 반환만 합니다. SQL이나 채점 로직을 두지 않습니다.
  - Service: `service`. 비즈니스 로직과 트랜잭션을 담당합니다.
  - Mapper: `mapper` 인터페이스와 `resources/org/mybatis/jpetstore/mapper/*.xml`. 메서드 이름과 XML의 id를 일치시킵니다.
  - Domain: `domain`.
  - View: `WEB-INF/jsp`. DB나 AI를 직접 호출하지 않습니다.
- 새 JSP는 `../common/IncludeTop.jsp`와 `../common/IncludeBottom.jsp`를 포함하고 기존 화면 스타일을 따릅니다.
- 화면 간격은 `jpetstore.css`의 공통 클래스를 사용합니다. 구역 제목(`h3`)은 `SectionTitle`, 페이지 맨 아래는 `<div class="PageEnd"></div>`, 오른쪽 `BackLink` 다음에는 `<div class="ClearFloat"></div>`를 둡니다. 폼 표 아래 제출 버튼은 `<div class="FormActions">`로 감쌉니다.
- `jpetstore.css`를 수정하면 `IncludeTop.jsp`의 CSS 주소 뒤 `?v=날짜`를 새 날짜로 바꿉니다. 바꾸지 않으면 브라우저가 예전 CSS를 계속 사용합니다.
- 로그인 회원은 기존 Controller처럼 세션의 `accountBean`에서 가져옵니다.
- 외부 AI API는 Service에서 `AiClient` 인터페이스로만 호출하고, HTTP 호출은 Spring `RestTemplate`을 사용합니다. 테스트에서는 Mock으로 바꿀 수 있어야 합니다.
- 기존 URL, 요청 파라미터, View 이름, 기존 테이블 구조와 초기 데이터를 변경하지 않습니다. 신규 테이블은 `pet_` 접두사를 사용합니다.
- DB 스키마나 초기 데이터를 바꿀 때는 MySQL 스크립트와 단위 테스트용 HSQLDB 스크립트를 함께 수정합니다. MySQL 스크립트는 앱 시작 시마다 실행되므로 `create table if not exists`, `INSERT IGNORE`로 작성합니다(아래 Pet License 예외 제외).
- Pet License 지식과 시험 정책은 `03-pet-dataload.sql`이 기준이며 `INSERT ... ON DUPLICATE KEY UPDATE`로 작성합니다. 문제는 `INSERT IGNORE`로 둡니다.
  - 예외: 문제 #1~#9는 개발과 테스트를 위한 Goldfish 샘플이라, 문제 내용만 파일 기준으로 갱신하고 상태는 유지합니다.
- 선택지, 정답, 필수 개념 같은 목록 값은 도메인에서 `List<String>`으로 다루고, DB에는 `|`로 구분한 문자열로 저장합니다(`StringListTypeHandler`).
- 관리자 화면 URL은 `/admin/`으로 시작합니다. `AdminInterceptor`가 로그인과 관리자(`pet_admin`) 여부를 확인합니다.
- 트랜잭션은 기존 `DataSourceTransactionManager`와 `@Transactional`을 사용하고, 변경 시 실패와 롤백 경로를 함께 고려합니다.
- 새 파일에는 기존 파일과 같은 라이선스 헤더를 붙입니다.
- 불필요한 전체 리팩토링이나 포맷 변경을 기능 수정과 섞지 않습니다. 단, 빌드 중 포매터가 자동으로 고친 내용은 해당 기능 변경과 함께 커밋합니다.

## 4. 설정 및 보안

- 비밀번호, 토큰, API 키 등 실제 인증 정보를 저장소에 작성하지 않습니다.
- AI API 키(`ANTHROPIC_API_KEY`, 선택 `ANTHROPIC_MODEL`)와 DB 접속 정보(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)는 환경변수로만 읽습니다. 키가 없으면 `AiClientConfig`가 `MockAiClient`를 씁니다. `.env`와 `*.properties`는 `.gitignore`에 포함되어 있으므로, 커밋이 필요한 설정 파일을 추가할 때는 무시 규칙을 먼저 확인합니다.
- 새로운 환경변수를 추가하면 `CONTRIBUTING.md`의 설정 및 보안, 테스트 및 검증 항목도 함께 검토합니다.
- 기존 SQL 초기 데이터 삭제, Docker volume 삭제, Git reset, 강제 푸시 등 복구가 어려운 작업은 사용자 승인 없이 실행하지 않습니다.

## 5. Git 규칙

- 기본 통합 브랜치는 `develop`입니다. `master`는 최종본이며 `develop`에서 Pull Request로만 반영합니다.
- 이슈는 사용하지 않습니다. 작업 내용은 Pull Request 설명에 적습니다.
- 기능 단위로 짧은 브랜치를 `develop`에서 만들고, 작업이 끝나면 Pull Request로 `develop`에 반영합니다.
- 브랜치 이름은 영문 소문자와 하이픈을 사용합니다.
  - 기능: `feat/기능명` (예: `feat/question-bank`)
  - 버그 수정: `fix/버그명`
  - 긴급 수정: `hotfix/수정명`
  - 리팩토링: `refactor/대상명`
  - 문서: `docs/문서명`
  - 설정: `chore/작업명`
- 커밋 메시지와 PR 제목은 다음 형식을 사용합니다.
  - 기능: `feat: 기능명`
  - 버그 수정: `fix: 수정 내용`
  - 리팩토링: `refactor: 변경 내용`
  - 테스트: `test: 테스트 내용`
  - 문서: `docs: 문서 내용`
  - 설정: `chore: 설정 내용`
- 한 커밋에는 가능한 한 하나의 목적만 포함합니다.
- Git 상태와 diff는 확인할 수 있지만, 스테이징, 커밋, 푸시는 사용자 요청이 있을 때만 실행합니다.

## 6. 검증 및 인계

- 파일 수정 후 가능한 범위에서 문법, 설정 구조, `git diff --check`를 확인합니다.
- Maven 빌드나 테스트가 필요하면 실행하지 않고 사용자에게 정확한 명령을 안내합니다.
  - 빌드·테스트: 로컬 MySQL을 실행하고 `./mvnw clean verify`
  - 실행: 로컬 MySQL을 실행하고 `./mvnw clean package -DskipTests` 후 `./mvnw cargo:run -P tomcat9` → http://localhost:8080/jpetstore/
- 실행하지 않은 검증을 성공했다고 표현하지 않습니다.
- 기존 테스트(단위 테스트, ScreenTransitionIT)에 영향이 있는 변경은 영향 범위를 함께 안내합니다.
- 최종 안내에는 변경 파일, 예상 영향, 검증한 항목, 사용자가 직접 확인할 항목을 포함합니다.
- URL, 테이블, 환경변수, 패키지 구조, 협업 규칙이 바뀌면 관련 문서도 함께 확인합니다.
