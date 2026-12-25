# 학습 API와 콘텐츠 반영 구현 계획 (WBS 9.1, #39)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Markdown 학습 콘텐츠를 서버가 켜질 때 검사해 DB에 반영하고, 목차·본문·확인 문제·진도 API 5개를 제공한다.

**Architecture:** 새 `learning` 패키지를 만들고 `question`과 `global`에만 의존한다(탈퇴 이벤트만 `member`에서 import). 콘텐츠 반영은 읽기(`ContentSource`) → 해석(`LessonContentParser`) → 검사(`LessonContentValidator`) → 저장(`LessonImporter`)으로 나눈다. 정답 판단은 `Lesson`·`Quiz` 도메인이 한다.

**Tech Stack:** Java 21, Spring Boot 4.2, JPA, `tools.jackson.dataformat:jackson-dataformat-yaml`(버전은 Boot가 관리, 3.1.8). Markdown 해석기는 넣지 않는다. 본문은 원문 그대로 내려보내고 화면(9.3)이 그린다.

**Spec:** `design/learning-design.md` (특히 6, 7절)

## Global Constraints

- 의존: `learning → question, global`. 다른 패키지는 `learning`을 모른다. controller → service → domain·repository.
- 테이블 이름은 snake_case 단수형, `ON DELETE CASCADE` 금지, H2와 MySQL 8에서 모두 동작하는 타입만(긴 글·목록은 TEXT).
- 본문 응답의 확인 문제 DTO에는 정답·설명·힌트 필드를 **두지 않는다**. 관련 면접 질문은 `id`, `content`만 보낸다.
- 정답 번호와 제출하는 답은 1부터 센다. 본문의 확인 문제는 2~3개.
- 한번 완료한 본문은 다시 틀려도, 내용이 바뀌어도 완료를 유지한다. 기초는 진도에 세지 않는다.
- 없는 본문은 `LESSON_NOT_FOUND`(404, "학습 내용을 찾을 수 없어요."), 답의 개수·번호가 맞지 않으면 `INVALID_INPUT`(400).
- 테스트 이름은 한국어 메서드명, 들여쓰기는 탭. 각 작업은 실패하는 테스트 → 구현 → 통과 → 커밋(`feat: ... (#39)`) 순서.

## 설계 문서가 맡긴 결정

| 항목 | 결정 | 이유 |
|---|---|---|
| 바뀌지 않은 파일 | `lesson.content_hash`(파일 원문의 SHA-256)가 같고 `active`면 건너뛴다 | 켤 때마다 확인 문제 행이 새로 생기는 것을 막는다 |
| 반영 시점 | `SmartInitializingSingleton` | 웹 서버가 요청을 받기 전에 끝난다. `ApplicationRunner`는 포트를 연 뒤에 돈다 |
| 켜고 끄기 | `technod.learning.import-on-startup`(기본 true, 테스트 false) | 테스트 DB에는 스택이 없어 항상 실패하기 때문. 초기 데이터 SQL과 같은 방식 |
| 추천 기초 | `quiz.basic`은 필수이고 그 본문의 `basics` 안에 있어야 한다 | 본문 응답에 이미 들어 있는 기초를 바로 펼치기 위해서 |
| 본문 속 `basic:` 링크 | 그 본문의 `basics` 안에 있어야 한다 | 위와 같다 |
| 쓸 수 없는 slug | `summary`, `progress` | `/api/lessons/summary`와 주소가 겹친다 |
| 연결 테이블 | `lesson_basic`, `lesson_question`은 `@ManyToMany` + `@OrderColumn(position)`. `created_at`을 두지 않는다 | 값이 없는 순수 연결 테이블. `db.md`에 예외로 적는다 |

## Review Focus

1. 콘텐츠 경로를 잘못 설정해 파일이 0개인데 DB에 본문이 있는 경우 → 전부 숨기지 말고 서버를 켜지 않는다 (작업 4)
2. [정답 확인]을 두 번 눌러 같은 제출이 동시에 온 경우 → 둘 다 완료로 응답하고 진도는 한 행만 남는다 (작업 6)
3. front matter 키를 잘못 쓴 경우(`quizes:`) → 조용히 무시하지 말고 파일 이름과 함께 실패한다 (작업 3)
4. 본문 안에 `---` 구분선이 있거나 줄바꿈이 CRLF인 파일 → 본문이 잘리지 않는다 (작업 3)
5. 완료한 뒤 기초로 바뀌거나 숨겨진 본문이 있는 경우 → 완료 수가 전체 본문 수를 넘지 않는다 (작업 5)

---

### 작업 1: 질문 코드와 스택 3개

**Files**
- Modify: `question/domain/Question.java`, `question/repository/QuestionRepository.java`, `resources/db/seed/00~05*.sql`, `Question.create`를 쓰는 테스트 8개
- Test: `question/seed/SeedDataTest.java`, `question/repository/QuestionRepositoryTest.java`

**Interfaces (Produces)**
- `Question.create(Stack stack, String code, String content, Difficulty difficulty, String gradingCriteria, String modelAnswer)`, `getCode()`. 컬럼 `code varchar(50) not null`, 유일 제약 `uk_question_code`
- `QuestionRepository.findAllByCodeIn(Collection<String> codes): List<Question>`

- [ ] `SeedDataTest`를 먼저 고친다: 스택은 `"Java", "DB", "Spring Boot", "CS", "OOP", "HTML·CSS", "JavaScript", "React"` 순서로 8개. 질문 수는 앞의 5개가 20, 뒤의 3개가 0. 질문 코드 전체가 `java|db|spring-boot|cs|oop` + `-01`~`-20`과 정확히 같다(100개).
- [ ] `QuestionRepositoryTest`: 같은 `code`로 두 번 저장하면 `DataIntegrityViolationException`. `findAllByCodeIn`은 숨긴 질문도 찾는다.
- [ ] 실패 확인 → 엔티티와 SQL 수정. SQL은 스크립트로 `code` 컬럼을 넣고, 번호는 파일의 `-- NN.` 주석을 그대로 쓴다. 새 스택 설명: `'시맨틱 태그, 레이아웃, 반응형'`(6), `'스코프, 비동기, 이벤트, DOM'`(7), `'컴포넌트, 상태, 렌더링, 훅'`(8)
- [ ] `./gradlew build` 통과, `git diff`에서 질문 본문이 바뀌지 않았는지 확인 → 커밋

### 작업 2: 학습 도메인과 리포지토리

**Files**
- Create: `learning/domain/{Lesson, LessonType, LessonRelations, Quiz, QuizResult, LessonProgress}.java`, `learning/repository/{LessonRepository, LessonProgressRepository, StackLessonCount}.java`
- Test: `learning/domain/{LessonTest, QuizTest}.java`, `learning/repository/{LessonRepositoryTest, LessonProgressRepositoryTest}.java`

**Interfaces (Produces)**
- `enum LessonType { MAIN, BASIC }`
- `Lesson extends BaseTimeEntity`: `slug`(varchar 100, `uk_lesson_slug`), `stack`, `type`, `unit`(varchar 50, null 가능), `displayOrder`(Integer, null 가능), `title`(100), `summary`(200), `body`(text), `contentHash`(char 64), `active`, `basics: List<Lesson>`, `quizzes: List<Quiz>`(`cascade=ALL, orphanRemoval`, position 순), `questions: List<Question>`. 인덱스 `idx_lesson_stack_order(stack_id, display_order)`
  - `static Lesson main(Stack, String slug, String unit, int order, String title, String summary, String body, String contentHash)`
  - `static Lesson basic(Stack, String slug, String title, String summary, String body, String contentHash)`
  - `void updateAsMain(...)`, `void updateAsBasic(...)`: 팩토리에서 slug만 뺀 인자. 둘 다 `active=true`로 만든다
  - `void replaceRelations(LessonRelations relations)`, `record LessonRelations(List<Lesson> basics, List<Quiz> quizzes, List<Question> questions)`
  - `boolean isUpToDate(String contentHash)`: 해시가 같고 active일 때만 true
  - `void deactivate()`, `boolean isMain()`
  - `List<QuizResult> grade(List<Integer> answers)`: 개수가 다르면 `BusinessException(INVALID_INPUT)`
- `Quiz extends BaseCreatedTimeEntity`: `static Quiz create(String question, List<String> options, int answer, String correct, String hint, Lesson basic)`, `QuizResult grade(int choice)`: 1~보기 수를 벗어나면 `INVALID_INPUT`. `position`은 `Lesson.replaceRelations`가 매긴다. (lesson_id, position)에는 인덱스만 두고 유일 제약은 걸지 않는다. Hibernate가 새 행을 먼저 넣고 옛 행을 지우기 때문이다
- `record QuizResult(Quiz quiz, boolean correct)`
- `LessonProgress extends BaseCreatedTimeEntity`: `static LessonProgress complete(Long memberId, Lesson lesson)`. 유일 제약 `uk_lesson_progress_member_lesson(member_id, lesson_id)`. `created_at`이 완료 시각
- `record StackLessonCount(Long stackId, long lessonCount)`
- `LessonRepository`
  - `Optional<Lesson> findBySlug(String slug)`
  - `Optional<Lesson> findBySlugAndTypeAndActiveTrue(String slug, LessonType type)`
  - `Optional<Lesson> findWithQuizzesBySlugAndTypeAndActiveTrue(String slug, LessonType type)`: `quizzes`, `quizzes.basic`을 함께 가져온다
  - `List<Lesson> findAllByStackIdAndTypeAndActiveTrueOrderByDisplayOrder(Long stackId, LessonType type)`
  - `Optional<Lesson> findFirstByStackIdAndTypeAndActiveTrueAndDisplayOrderGreaterThanOrderByDisplayOrder(Long stackId, LessonType type, int displayOrder)`
  - `List<Lesson> findAllByActiveTrue()`
  - `List<StackLessonCount> countMainByStack()`
- `LessonProgressRepository`
  - `boolean existsByMemberIdAndLessonId(Long memberId, Long lessonId)`
  - `Set<Long> findCompletedLessonIds(Long memberId, Long stackId)`
  - `List<StackLessonCount> countCompletedByStack(Long memberId)`: 활성 MAIN만 센다
  - `int deleteAllByMemberId(Long memberId)`

- [ ] 도메인 테스트: 맞힌 답은 `correct=true`, 틀린 답은 false. 보기 3개일 때 0과 4는 `INVALID_INPUT`. 답이 모자라거나 남으면 `INVALID_INPUT`. `deactivate()` 뒤에는 같은 해시여도 `isUpToDate`가 false. `updateAsBasic`을 부르면 `unit`과 `displayOrder`가 null
- [ ] 리포지토리 테스트: 저장하고 `em.clear()`한 뒤 `basics`·`quizzes`·`questions`의 순서가 넣은 순서와 같다. `replaceRelations`로 확인 문제를 3개에서 2개로 바꾸면 `quiz` 행이 2개다. 개수 조회는 BASIC과 숨긴 본문을 빼고 센다. 다음 본문 조회는 숨긴 본문을 건너뛴다. 같은 회원·본문의 진도를 두 번 저장하면 `DataIntegrityViolationException`
- [ ] 실패 확인 → 구현 → 통과 → 커밋

### 작업 3: 콘텐츠 읽기, 해석, 검사

**Files**
- Create: `learning/content/{ContentSource, ContentFile, LessonContent, QuizContent, LessonContentParser, LessonContentValidator, InvalidContentException}.java`, `learning/content/infra/ClasspathContentSource.java`
- Modify: `build.gradle`(YAML 의존성), `application.yml`(`technod.learning.content-location: "classpath*:content/*/*.md"`)
- Test: `learning/content/{InMemoryContentSource, LessonContentFixtures}.java`(보조), `{LessonContentParserTest, LessonContentValidatorTest, ClasspathContentSourceTest}.java`, `src/test/resources/content-test/java/{synchronized, thread}.md`

**Interfaces (Produces)**
- `interface ContentSource { List<ContentFile> readAll(); }`, `record ContentFile(String path, String raw)`: `path`는 `java/synchronized.md` 형식
- `record LessonContent(String path, String slug, String hash, String stack, LessonType type, String unit, Integer order, String title, String summary, List<String> basics, List<String> questions, List<QuizContent> quizzes, String body)`: 목록은 null이면 빈 목록
- `record QuizContent(String question, List<String> options, int answer, String correct, String hint, String basic)`
- `LessonContentParser.parse(ContentFile): LessonContent`: slug는 확장자를 뺀 파일 이름. 형식이 틀리면 `InvalidContentException`
- `LessonContentValidator.validate(List<LessonContent> contents, Set<String> stackNames, Set<String> questionCodes): List<String>`: 오류 문장 목록(`"java/a.md: 이유"`). 문제가 없으면 빈 목록
- `InvalidContentException(List<String> errors)`: 메시지에 모든 오류를 줄바꿈으로 담는다

- [ ] 해석 테스트: 설계 문서 6절의 예시를 그대로 읽어 모든 필드가 맞다. CRLF 파일과 LF 파일의 결과(해시 포함)가 같다. 본문 안의 `---`는 본문에 남는다. `quizes:` 같은 모르는 키, front matter 없음, 닫는 `---` 없음은 모두 파일 이름이 든 `InvalidContentException`
- [ ] 검사 테스트(하나씩 어긴 입력 → 해당 파일 이름이 든 오류 1개): 없는 스택 / slug 중복(다른 폴더의 같은 파일 이름) / slug가 `[a-z0-9]+(-[a-z0-9]+)*`가 아님 / `summary`·`progress` slug / 제목·요약·본문이 비었거나 컬럼 길이(100·200) 초과 / MAIN에 `unit`이나 `order` 없음 / 같은 스택에서 MAIN의 `order` 중복 / 확인 문제 1개·4개 / 보기 2개 미만 또는 빈 보기 / 정답 번호 0·보기 수+1 / 확인 문제의 `question`·`correct`·`hint`가 비었거나 500자 초과 / `basics`가 없는 slug나 MAIN을 가리킴 / `quiz.basic`이나 본문의 `](basic:slug)` 링크가 `basics`에 없음 / 없는 질문 코드 / BASIC에 `unit`·`order`·`basics`·`quizzes`·`questions`가 있음. 정상 묶음은 빈 목록. 오류가 두 파일에 있으면 둘 다 알려 준다
- [ ] 클래스패스 테스트: `content-test`에서 2개를 읽고 `path`가 `java/synchronized.md`다. 맞는 파일이 없으면 빈 목록
- [ ] 실패 확인 → 구현(`YAMLMapper`에 `FAIL_ON_UNKNOWN_PROPERTIES`를 켠다. 줄바꿈을 LF로 바꾼 뒤 해시를 구한다) → 통과 → 커밋

### 작업 4: DB 반영과 시작할 때 실행

**Files**
- Create: `learning/content/{LessonImporter, ContentImportOnStartup, ImportSummary}.java`
- Modify: `application.yml`(`technod.learning.import-on-startup: true`), `src/test/resources/config/application-local.yml`(false)
- Test: `learning/content/{LessonImporterTest, LearningContentTest}.java`

**Interfaces**
- Consumes: 작업 2의 도메인·리포지토리, 작업 3의 전부, `QuestionRepository.findAllByCodeIn`
- Produces: `LessonImporter.importAll(): ImportSummary`(`@Transactional`), `record ImportSummary(int created, int updated, int unchanged, int hidden)`

- [ ] `LessonImporterTest`(`@DataJpaTest` + `InMemoryContentSource`)
  - 처음 반영하면 본문·기초·확인 문제·질문 연결이 저장된다. 파일 순서가 기초보다 본문이 먼저여도 된다
  - 그대로 다시 반영하면 `unchanged`만 늘고 `quiz` ID가 그대로다
  - 내용을 고치면 같은 행(ID)이 바뀌고 진도가 남아 있다
  - 파일이 없어지면 `active=false`, 다시 생기면 같은 행이 살아난다
  - 오류가 하나라도 있으면 `InvalidContentException`이고 아무것도 저장되지 않는다. 해석 오류와 검사 오류를 한 번에 모아 알려 준다
  - 파일이 0개인데 활성 본문이 있으면 `InvalidContentException`. 본문도 없으면 그냥 끝난다
- [ ] `LearningContentTest`(`@SpringBootTest`, 자체 H2 DB, 초기 데이터 SQL 실행, `import-on-startup=true`): 실제 `content/`가 오류 없이 반영된다. 9.2부터 잘못된 콘텐츠를 빌드에서 거르는 테스트다
- [ ] 실패 확인 → 구현. 두 단계로 저장한다: 모든 글을 먼저 저장하고, 바뀐 글만 `replaceRelations`. `ContentImportOnStartup`은 `SmartInitializingSingleton`이고 `@ConditionalOnProperty`로 켜며, 결과를 INFO 로그 한 줄로 남긴다 → 통과 → 커밋

### 작업 5: 조회 API 4개

**Files**
- Create: `learning/service/LessonService.java`, `learning/controller/LessonController.java`, `learning/dto/{StackLessonCountResponse, StackProgressResponse, CurriculumResponse, LessonResponse}.java`
- Modify: `ErrorCode.java`(`LESSON_NOT_FOUND`), `SecurityConfig.java`(GET `/api/lessons/summary` 공개)
- Test: `learning/service/LessonServiceTest.java`, `learning/LearningFlowIntegrationTest.java`

**Interfaces (Produces)**
- `LessonService`(`@Transactional(readOnly = true)`): `countLessons()`, `countCompleted(Long memberId)`, `findCurriculum(Long memberId, Long stackId)`, `findLesson(Long memberId, String slug)`
- 응답

```json
// GET /api/lessons/summary : 본문이 있는 스택만
[ { "stackId": 1, "lessonCount": 15 } ]
// GET /api/lessons/progress : 완료한 본문이 있는 스택만
[ { "stackId": 1, "completedCount": 13 } ]
// GET /api/stacks/{stackId}/lessons : nextSlug는 순서상 완료하지 않은 첫 본문, 모두 마쳤거나 본문이 없으면 null
{ "stackId": 1, "stackName": "Java", "nextSlug": "synchronized",
  "units": [ { "name": "스레드", "lessons": [ { "slug": "synchronized", "title": "...", "summary": "...", "completed": false } ] } ] }
// GET /api/lessons/{slug} : next는 같은 스택의 다음 본문, 없으면 null
{ "slug": "synchronized", "stackId": 1, "stackName": "Java", "unit": "스레드", "title": "...", "summary": "...",
  "body": "Markdown 원문", "completed": false,
  "basics": [ { "slug": "thread", "title": "...", "body": "..." } ],
  "quizzes": [ { "question": "...", "options": ["...", "..."] } ],
  "questions": [ { "id": 17, "content": "..." } ],
  "next": { "slug": "deadlock", "title": "..." } }
```

- [ ] 서비스 테스트: 단원은 처음 나온 순서로 묶인다. `nextSlug`는 뒤쪽 본문을 먼저 완료했어도 순서상 첫 미완료 본문이다. 모두 마치면 null. 없는 스택은 `STACK_NOT_FOUND`. 본문이 없는 스택은 빈 `units`. 기초 slug와 숨긴 본문은 `LESSON_NOT_FOUND`. 숨긴 면접 질문은 `questions`에서 빠진다
- [ ] 통합 테스트: `summary`만 로그인 없이 200, 나머지 셋은 401. 본문 응답 JSON 전체에 `answer`, `correct`, `hint`, `gradingCriteria`, `modelAnswer` 키가 없다. 완료한 본문을 숨기면 `completedCount`에서 빠진다
- [ ] 실패 확인 → 구현 → 통과 → 커밋

### 작업 6: 확인 문제 제출과 탈퇴 처리

**Files**
- Create: `learning/service/QuizService.java`, `learning/dto/{QuizSubmissionRequest, QuizSubmissionResponse}.java`, `learning/event/LessonProgressCleaner.java`
- Modify: `LessonController.java`
- Test: `learning/service/QuizServiceTest.java`, `learning/controller/LessonControllerTest.java`, `LearningFlowIntegrationTest.java`

**Interfaces (Produces)**
- `QuizService.submit(Long memberId, String slug, QuizSubmissionRequest request): QuizSubmissionResponse`
- `record QuizSubmissionRequest(@NotEmpty List<@NotNull Integer> answers)`
- 응답 `200`. 맞은 문제는 `explanation`만, 틀린 문제는 `hint`와 `basicSlug`만 채우고 나머지는 null. 정답 번호는 어디에도 넣지 않는다. `completed`는 이번에 틀렸어도 전에 완료했으면 true

```json
{ "results": [ { "correct": true, "explanation": "...", "hint": null, "basicSlug": null },
               { "correct": false, "explanation": null, "hint": "...", "basicSlug": "count-plus-plus" } ],
  "completed": false }
```

- `LessonProgressCleaner`: `MemberWithdrawnEvent`를 받는 `@EventListener` + `@Transactional(propagation = MANDATORY)`. `attempt`의 `MemberWithdrawnListener`와 빈 이름이 겹치지 않게 이름을 다르게 둔다

- [ ] 서비스 테스트: 모두 맞히면 진도가 저장되고 `completed=true`. 하나라도 틀리면 저장하지 않는다. 완료한 뒤 틀려도 `completed=true`이고 진도가 남는다. 저장이 유일 제약에 걸리면(`DataIntegrityViolationException`) 완료로 본다. 기초 slug는 `LESSON_NOT_FOUND`
- [ ] 컨트롤러 테스트: 빈 `answers`, `null`이 든 `answers`, 본문 없음은 400
- [ ] 통합 테스트: 두 스레드가 동시에 정답을 제출하면 둘 다 200이고 진도는 1행이다. 탈퇴 이벤트는 그 회원의 진도만 지우고, 롤백하면 남는다. 이때 `attempt`의 풀이도 함께 지워진다
- [ ] 실패 확인 → 구현. `submit`에는 `@Transactional`을 붙이지 않는다(유일 제약 오류를 잡아도 트랜잭션이 롤백 대상이 되기 때문) → 통과 → 커밋

### 작업 7: 문서와 마무리

- [ ] 규칙 문서: `architecture.md`(`learning` 패키지·의존·패턴), `db.md`(테이블 10개, 연결 테이블 예외, `lesson_progress.member_id` 외래 키도 7.1에서 추가), `seed-data.md`(질문 코드, 스택 8개), `backend/tech-stack.md`(YAML 모듈), `api.md`(열린 API에 본문 수 추가), `testing.md`(`import-on-startup`), `decisions.md`(`technod.learning.*`). 콘텐츠 작성 규칙은 `docs/backend/learning-content.md`를 새로 만들고(`paths: backend/src/main/resources/content/**`) `CLAUDE.md` 표에 추가한다
- [ ] Notion: 아키텍처(패키지 구조, 의존 그림, 패턴), ERD(테이블 5개, `question.code`), REST API(엔드포인트 5개, `LESSON_NOT_FOUND`). `.claude/notion-map.md`도 맞춘다
- [ ] 7.1 이슈(#20)에 "스택·질문 초기 데이터를 먼저 넣고 서버를 켠다"를 더한다
- [ ] 의존 방향·중복·책임 점검 → `./gradlew build` → `content-test`의 파일로 앱을 띄워 5개 API를 직접 호출해 본다 → 커밋 → PR을 올릴지 묻는다
