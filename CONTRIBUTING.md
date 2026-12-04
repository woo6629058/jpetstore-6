# JPetStore-6 Contributing Guide

이 문서는 JPetStore-6 저장소에서 작업하는 팀원이 따라야 하는 협업 규칙입니다. 에이전트 작업 규칙은 `AGENTS.md`를 함께 참고합니다.

## 1. 브랜치 전략

간소화된 Git Flow를 사용합니다.

- `master`: 최종본 브랜치입니다. 발표, 제출, 배포할 상태만 반영합니다.
- `develop`: 기능 통합 및 테스트용 브랜치입니다. `develop`에 반영되면 GitHub Actions(Deploy)가 서버(http://3.39.9.92:8080/jpetstore/)에 자동 배포합니다. 반영까지 5~10분 걸립니다.
- `feat/*`, `fix/*` 등: 작업 브랜치입니다. 항상 `develop`에서 만듭니다.
- 기본 흐름은 `feat/*` -> PR -> `develop` -> 최종 반영 시 PR -> `master`입니다.
- `master`와 `develop`에는 직접 push하지 않습니다.

## 2. 브랜치 네이밍

브랜치 이름은 영문 소문자와 하이픈을 사용합니다.

- 기능 개발: `feat/기능명`
- 버그 수정: `fix/버그명`
- 긴급 수정: `hotfix/수정명`
- 리팩토링: `refactor/대상명`
- 문서: `docs/문서명`
- 설정: `chore/작업명`

예시:

```text
feat/question-bank
feat/exam
fix/cart-license-check
refactor/catalog-service
docs/contributing
chore/ci-workflow
```

작업을 시작할 때는 최신 `develop` 기준으로 브랜치를 만듭니다.

```bash
git switch develop
git pull origin develop
git switch -c feat/기능명
```

작업이 길어지면 중간에 최신 `develop`을 받아 충돌을 미리 해결합니다.

```bash
git switch develop
git pull origin develop
git switch feat/기능명
git merge develop
```

## 3. 커밋 메시지

커밋 메시지와 PR 제목은 아래 형식을 사용합니다.

```text
<타입>: <작업 내용>
```

사용 가능한 타입은 다음과 같습니다.

- `feat`: 기능 추가
- `fix`: 버그 수정
- `refactor`: 리팩토링
- `test`: 테스트
- `docs`: 문서
- `chore`: 빌드, 설정, 의존성

예시:

```text
feat: AI 초안 생성 및 문제 은행 검수·발행 기능 구현
feat: 발행 문제 기반 시험 출제 및 응시 화면 구현
fix: 장바구니 담기 시 인증서 확인 누락 수정
refactor: 시험 출제 로직을 ExamService로 분리
test: 서술형 채점 서비스 단위 테스트 추가
docs: 기여 가이드 브랜치 및 커밋 규칙 정리
chore: OpenPDF 및 Jackson 의존성 추가
```

한 커밋에는 가능한 한 하나의 목적만 포함합니다.

## 4. PR 규칙

- PR은 기능 단위로 생성하고, PR 제목은 커밋 메시지와 같은 형식으로 씁니다. 예: `feat: 발행 문제 기반 시험 출제 및 응시 화면 구현`
- PR 대상 브랜치는 기본적으로 `develop`입니다.
- 최종 반영할 변경만 `develop`에서 `master`로 PR을 생성합니다. `master` 병합은 merge commit 방식을 사용합니다.
- 팀원 1명 이상 승인 후 병합합니다.
- 충돌 해결 책임자는 PR 작성자입니다.
- PR에는 템플릿에 맞춰 작업 내용, 변경 사항, 스크린샷, 리뷰 요구사항, 테스트 결과를 포함합니다.

PR을 올리기 전에는 다음 항목을 확인합니다.

- 변경 범위가 한 기능 안에서 설명 가능한 크기인지 확인합니다.
- 새로 추가한 URL과 화면을 PR에 적습니다. 기존 URL, 요청 파라미터, View 이름은 변경하지 않습니다.
- 신규 테이블, 초기 데이터, 환경변수, 외부 AI API 연동 변경 여부를 PR에 적습니다.
- 테스트 방법과 결과를 PR에 적습니다.
- 불필요한 로그, 주석, 민감 정보가 포함되지 않았는지 확인합니다.

## 5. Java 코드 컨벤션

- 클래스 이름은 PascalCase를 사용합니다.
- 변수와 메서드는 camelCase를 사용합니다.
- 상수는 UPPER_SNAKE_CASE를 사용합니다.
- 새로 만드는 클래스는 생성자 주입을 사용합니다. 필드 주입을 쓰는 기존 Controller는 기존 방식을 유지합니다.
- Java 17 기준으로 작성합니다.
- 비즈니스 로직은 Controller가 아니라 Service에 둡니다.
- Mapper는 데이터 접근 책임만 갖도록 유지하고, 인터페이스 메서드 이름과 XML의 id를 일치시킵니다.
- 외부 AI API는 Service에서 `AiClient` 인터페이스로만 호출하고, HTTP 호출은 Spring `RestTemplate`을 사용합니다.
- 로그인 회원은 세션의 `accountBean`에서 가져옵니다.
- 새 파일에는 기존 파일과 같은 라이선스 헤더를 붙입니다.
- 불필요한 전체 포맷 변경과 기능 변경을 한 PR에 섞지 않습니다. 빌드 중 포매터가 자동으로 고친 내용은 함께 커밋합니다.
- 로그에는 비밀번호, API 키, 개인 식별 정보를 남기지 않습니다.

## 6. 화면(JSP) 규칙

- 새 화면은 `src/main/webapp/WEB-INF/jsp` 아래에 둡니다. 회원 화면은 `license/`, 관리자 화면은 `admin/`에 둡니다.
- 새 JSP는 `../common/IncludeTop.jsp`와 `../common/IncludeBottom.jsp`를 포함합니다.
- 화면 간격은 `jpetstore.css`의 공통 클래스로 맞춥니다. 구역 제목은 `<h3 class="SectionTitle">`, 페이지 맨 아래는 `<div class="PageEnd"></div>`, 오른쪽 위 `BackLink` 다음에는 `<div class="ClearFloat"></div>`를 둡니다. 폼 표 아래 제출 버튼은 `<div class="FormActions">`로 감쌉니다.
- `jpetstore.css`를 수정하면 `IncludeTop.jsp`의 CSS 주소 뒤 `?v=날짜`를 새 날짜로 바꿉니다. 바꾸지 않으면 브라우저가 예전 CSS를 계속 사용합니다.
- 링크와 이미지 경로는 `${pageContext.request.contextPath}`로 시작합니다.
- JSP에서 DB나 AI를 직접 호출하지 않고, Controller가 Model에 담아 준 값만 출력합니다.
- 기존 JPetStore 화면의 구성과 스타일을 따릅니다.

## 7. DB 규칙

- DB는 MySQL 8입니다. 서버는 AWS RDS를 사용합니다.
- 로컬은 각자 설치한 MySQL을 사용하고, `DB_USERNAME`, `DB_PASSWORD` 환경변수로 본인 계정을 지정합니다. (Docker를 쓰면 `docker compose up -d mysql`)
- 앱이 시작할 때 `database/mysql/`의 스크립트로 `jpetstore` DB, 테이블, 초기 데이터가 자동으로 만들어집니다. 이미 있는 테이블은 건너뛰고, 데이터는 아래 규칙을 따릅니다.
- 기존 Mapper가 테이블 이름을 대문자로 쓰므로 MySQL은 `lower_case_table_names=1`로 실행합니다. `docker-compose.yaml`에 설정되어 있으며, 서버에 MySQL을 직접 설치할 때도 같은 설정이 필요합니다.
- 스키마와 초기 데이터는 MySQL 스크립트(`src/main/resources/database/mysql/`)로 관리합니다. 테이블은 `create table if not exists`, 초기 데이터는 `INSERT IGNORE`로 작성합니다(Pet License 지식·정책은 아래 예외).
- Pet License 초기 데이터는 `03-pet-dataload.sql`에 둡니다. 선택지·정답·필수 개념 같은 목록 값은 `|`로 구분해 저장합니다.
- 지식(`pet_knowledge`)과 시험 정책(`pet_exam_policy`)은 `03-pet-dataload.sql`이 기준입니다. `INSERT ... ON DUPLICATE KEY UPDATE`로 작성해 파일을 고치면 다음 앱 시작 때 DB에도 반영됩니다. 시험 정책에 등록하지 않은 상품의 위험도는 일반입니다. 문제(`pet_question`)는 관리자 검수 결과를 덮어쓰지 않도록 `INSERT IGNORE`로 둡니다.
  - 예외: 문제 #1~#9는 개발과 테스트를 위한 Goldfish 샘플입니다. 지식이 바뀌면 함께 맞출 수 있도록 문제 내용(문제·선택지·정답·필수 개념·해설)만 파일 기준으로 갱신하고, 발행·반려 같은 상태는 그대로 둡니다.
- 단위 테스트는 HSQLDB 내장 DB로 실행합니다. 스키마나 초기 데이터를 바꾸면 HSQLDB 스크립트(`jpetstore-hsqldb-schema.sql`, `jpetstore-hsqldb-dataload.sql`)도 함께 수정합니다.
- 신규 테이블은 `pet_` 접두사를 사용합니다. 회원·상품과 연결되는 데이터는 기존 `ACCOUNT.userid`, `PRODUCT.productid`를 외래키로 참조합니다.
- 기존 테이블 구조와 기존 초기 데이터를 변경하지 않습니다.
- 이미 있는 테이블의 구조를 바꾼 경우에는 자동으로 반영되지 않습니다. 로컬 `jpetstore` DB를 삭제(Docker는 `docker compose down -v`)한 뒤 앱을 다시 실행합니다. 로컬 DB 데이터가 모두 삭제되므로 주의합니다.

## 8. 설정 및 보안

- 비밀번호, 토큰, API 키, SSH 키 등 실제 인증 정보는 저장소에 작성하지 않습니다.
- AI API 키와 DB 접속 정보(`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)는 환경변수로 주입합니다.
  - `ANTHROPIC_API_KEY`가 있으면 Claude API(기본 모델 `claude-haiku-5-5`, `ANTHROPIC_MODEL`로 변경 가능)를 쓰고, 없으면 `MockAiClient`로 동작합니다.
  - 로컬은 `~/.zshrc`에 `export ANTHROPIC_API_KEY=...`, 서버는 `/etc/jpetstore.env`에 `ANTHROPIC_API_KEY=...`로 넣습니다.
- `.env`와 `*.properties`는 `.gitignore`에 포함되어 있습니다.
- 예시가 필요하면 실제 값이 아닌 샘플 값만 문서화합니다.
- 기존 SQL 초기 데이터 삭제, 공용 DB 데이터 삭제, Git reset, 강제 푸시 등 복구가 어려운 작업은 사전 합의 후 진행합니다.

## 9. 테스트 및 검증

작업 성격에 맞는 검증을 수행하고 PR에 결과를 남깁니다.

- 빌드·전체 테스트: `./mvnw clean verify` (JDK 21). 화면 전환 테스트가 실제 DB로 실행되므로 로컬 MySQL을 먼저 실행합니다.
- 단위 테스트: Service처럼 순수 로직이 있는 코드. Mapper와 `AiClient`는 Mockito로 대체하고, 실제 AI API는 호출하지 않습니다.
- Mapper 테스트: 기존 `MapperTestContext`처럼 HSQLDB 내장 DB를 사용합니다.
- 화면 전환 테스트: `ScreenTransitionIT`. 구매 제한 등으로 시나리오가 바뀌면 테스트 코드를 수정하되 기존 화면 전환 검증 항목은 유지합니다.
- 직접 실행 확인: 로컬 MySQL을 실행하고 `./mvnw clean package -DskipTests` 후 `./mvnw cargo:run -P tomcat9` → http://localhost:8080/jpetstore/ (j2ee / j2ee)

### 금붕어 시험 결과 초기화

- 금붕어(`FI-FW-02`) 사전학습 페이지의 응시 이력 아래에서 사용할 수 있습니다.
- 삭제 동의 후 본인 계정의 금붕어 점수, 답안, 출제 기록, 응시 이력을 삭제합니다. 진행 중인 미제출 시험도 취소되며, 학습 완료 기록과 다른 상품/회원의 기록은 유지합니다.
- 삭제한 기록은 복구할 수 없습니다. 채점 중이거나 인증서가 발급된 시험은 초기화할 수 없습니다.
- 요청은 `POST /license/exam/reset-goldfish`이며 로그인 세션, `licenseToken`, `confirmed=true`가 필요합니다. 상품과 회원은 요청으로 지정할 수 없습니다.

## 10. 문서 업데이트 기준

아래 변경이 있으면 관련 문서를 함께 수정합니다.

- 환경변수가 추가되면 이 문서의 설정 및 보안, 테스트 및 검증 항목을 확인합니다.
- DB 접속 방식이나 Docker 설정이 바뀌면 이 문서의 DB 규칙과 테스트 및 검증 항목을 확인합니다.
- 패키지 구조나 화면 위치가 바뀌면 CONTRIBUTING, AGENTS를 확인합니다.
- 협업 규칙이 바뀌면 CONTRIBUTING, AGENTS, PR 템플릿을 확인합니다.
- DB 구조가 바뀌면 PR에 변경 의도와 주요 변경 내용을 적습니다.
