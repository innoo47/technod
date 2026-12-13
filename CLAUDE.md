# TechNod

신입 백엔드 개발자 준비생이 Java, DB, Spring Boot, CS, OOP 면접 질문에 서술형으로 답하고, Claude API로 점수·피드백·꼬리 질문을 받는 웹 서비스입니다. 개인 학습 프로젝트이며, **OOP·아키텍처·유지보수 연습**이 이 프로젝트의 목적입니다. 코드를 쓸 때는 기능이 동작하는 것만큼 아래 설계 규칙을 지키는 것을 중요하게 봅니다.

## 설계 문서 (기준 문서)

구현 중 판단이 필요하면 아래 문서를 먼저 확인하고, 문서와 다르게 구현해야 하면 임의로 바꾸지 말고 먼저 묻습니다. 설계를 바꾸면 해당 문서도 함께 고칩니다.

| 문서 | 위치 |
|---|---|
| 기획 개요 (범위, 결정 사항) | [Notion: TechNod 기획 개요](https://app.notion.com/p/4262bf4d572681d1879dce45bd00b59e) |
| 아키텍처·패키지 설계 (SOLID, 디자인 패턴) | [Notion](https://app.notion.com/p/42d2bf4d5726819cab14faf188a6dd98) |
| ERD | [Notion](https://app.notion.com/p/42d2bf4d5726813ea82aed4c11a07334) |
| REST API | [Notion](https://app.notion.com/p/42d2bf4d5726816da888edb7f5988b93) |
| AI 채점 프롬프트·응답 형식 | [Notion](https://app.notion.com/p/42d2bf4d572681adb42cc77494c8acf8) |
| 요구사항 명세(FR/NFR)·WBS | [Google Sheets: TechNod 요구사항 명세서](https://docs.google.com/spreadsheets/d/1T2KXNLAp8UNdM8-O2gRcmZ581MAi2Pamb8LS8cNDG6s/edit) |
| 화면설계서 (SCR-01~08) | [Google Slides: TechNod 화면설계서](https://docs.google.com/presentation/d/1hpvJfXJn2tuvcm9KFDGlWDiAn_P7hSs-_3pAFJaCdwA/edit) |
| 디자인 시안 (실행 가능한 HTML) | `design/prototype.html`, 아이콘 `design/technod-icon.svg` |

### 문서 동기화

구현하면서 위 문서에 적힌 내용이 바뀌거나 추가되거나 빠지면, 같은 작업 안에서 해당 문서도 고친다. 코드와 문서가 어긋난 채로 작업을 끝내지 않는다.

| 바뀐 것 | 고칠 문서 |
|---|---|
| 범위, 결정 사항, 설정값(`technod.*`), 구현 규칙 | 기획 개요, 해당 규칙 파일(`CLAUDE.md`, `backend/CLAUDE.md`, `frontend/CLAUDE.md`, `.claude/rules/*.md`) |
| 패키지·클래스 구성, 의존 방향, SOLID·패턴 적용 위치 | 아키텍처·패키지 설계 |
| 테이블, 컬럼, 제약, 인덱스 | ERD |
| 엔드포인트, 요청·응답 필드, `ErrorCode` | REST API |
| 프롬프트, `GradingOutput`, 재시도·실패 처리 | AI 채점 프롬프트·응답 형식 |
| 요구사항(FR/NFR) 추가·변경·삭제 | 요구사항 명세서의 요구사항 탭 |
| 작업 시작·완료 | 요구사항 명세서의 WBS 탭 상태 열 |
| 화면 구성, 화면 문구, 흐름 | 화면설계서, `design/prototype.html` |

- 문서와 다르게 구현해야 할 때는 먼저 묻는다. 동의를 받으면 코드와 문서를 함께 고친다.
- 문서에 없는 내부 구현(private 메서드, 테스트 보조 클래스 등)은 문서에 옮기지 않는다.
- 작업을 마칠 때 어느 문서의 어느 부분을 고쳤는지 알린다. 문서를 고치지 못했으면(권한, 연결 오류 등) 그 사실과 고쳐야 할 내용을 알린다.
- Notion은 Notion 커넥터, Sheets·Slides는 Google 커넥터로 제자리에서 고친다. 새 문서를 만들지 않는다.

## 기술 스택 요약

백엔드 Java 21 · Spring Boot 4.2 · JPA · Security(JWT) · Gradle 9 / 프론트엔드 React(Vite) · React Router · axios / DB 개발 H2, 운영 RDS(MySQL 8) / AI 채점 Anthropic Java SDK / 배포 EC2 + RDS + S3. 자세한 내용은 아래 분할 문서에 있다.

라이브러리·SDK의 API를 쓰거나 설정할 때는 기억에 의존하지 말고 Context7 등으로 최신 문서를 확인한 뒤 작성한다. 특히 Anthropic SDK의 클래스·빌더 이름은 추측하지 않는다.

## 폴더 구조와 규칙 문서

`~/Desktop/Dev/SubProject`는 사이드 프로젝트를 모아 두는 폴더이고, TechNod는 그 안의 `technod/`에서 진행한다. Claude Code도 `technod/`에서 실행한다.

```
technod/
├── CLAUDE.md                 항상 읽힘: 개요, 문서, 결정 사항, 작업 방식, Git
├── .claude/rules/api.md      API 규칙 (컨트롤러·DTO·오류, 프론트 src를 다룰 때)
├── .claude/rules/grading.md  AI 채점 규칙 (grading·attempt 패키지를 다룰 때)
├── design/                   디자인 시안 (수정 시 화면설계서와 맞춘다)
├── backend/                  Spring Boot (com.technod)
│   └── CLAUDE.md             백엔드 스택·명령어·아키텍처·DB·테스트 규칙
└── frontend/                 React (Vite)
    └── CLAUDE.md             프론트엔드 규칙
```

하위 `CLAUDE.md`와 `paths`가 있는 `.claude/rules/*.md`는 해당 경로의 파일을 읽거나 고칠 때 자동으로 읽힌다. 파일을 건드리기 전에 그 영역의 규칙이 필요하면(설계 문서 수정 등) 해당 문서를 직접 읽는다. 규칙을 고칠 때는 그 내용이 있는 파일 한곳만 고친다.

## 도메인 규칙과 결정 사항

바뀔 수 있는 숫자는 코드에 박지 말고 `application.yml`의 `technod.*` 설정값으로 둔다.

| 항목 | 값 | 설정 |
|---|---|---|
| 면접 스택 | Java, DB, Spring Boot, CS, OOP (스택별 20문항) | `stack` 테이블 |
| 오답 노트 | 질문별 **가장 최근** 풀이가 70점 미만인 질문. 다시 풀어 70점 이상이면 빠진다 | `technod.wrong-note.threshold=70` |
| 하루 채점 횟수 | 30회. 채점 **성공**만 센다. Asia/Seoul 자정 기준 | `technod.grading.daily-limit=30` |
| 답변 길이 | 1~3,000자 | DTO `@Size` |
| 닉네임 / 비밀번호 | 2~10자, 중복 허용 / 8자 이상, BCrypt | DTO 검증 |
| 프로필 사진 | JPG·PNG·WEBP, 5MB 이하, 매직 넘버로 형식 확인. DB에는 URL이 아닌 저장소 키 저장 | `member.profile_image_key` |
| JWT | access 1시간(응답 본문, 프론트는 메모리에만 보관) / refresh 14일(HttpOnly·Secure·SameSite=Strict 쿠키, Path=`/api/auth`, DB에 SHA-256 해시로 저장, 재발급마다 교체, 이미 교체된 토큰이 오면 그 회원 토큰 전부 삭제) | `technod.jwt.*` |

## 작업 방식

- 작업 단위는 WBS 번호(3.x 환경 구성 → 4.x 백엔드 → 5.x 프론트엔드 → 6.x 테스트 → 7.x 배포)를 따른다. 작업을 시작하고 끝낼 때 WBS의 상태 열을 직접 갱신한다(위 "문서 동기화").
- 범위 밖 기능(꼬리 질문 이어 답하기, 난이도 필터, AI 질문 생성, 소셜 로그인)은 확장 단계라 MVP에서 구현하지 않는다.
- 기능을 하나 끝낼 때마다 의존 방향, 중복, 책임 분리를 점검한다(WBS 6.4).
- 브라우저 작업은 Chrome의 inu 프로필(inu9947@gmail.com)로 한다.
- 아직 정하지 않은 것: 채점 응답 시간 목표(NFR-07, 실측 후 결정).

## Git 규칙 (GitHub Flow + 이슈)

- 저장소: [innoo47/technod](https://github.com/innoo47/technod) (공개). 루트(`technod/`)가 저장소 루트다.
- 모든 작업은 GitHub 이슈에서 시작한다. WBS 항목 하나가 이슈 하나다(제목 `[WBS 4.1] ...`, 라벨·마일스톤은 단계 이름). 이슈 본문에 할 일 체크리스트, 관련 FR/NFR, 화면, 참고 문서, 브랜치 이름이 있다.
- WBS에 없는 작업(버그, 문서 정리 등)도 먼저 이슈를 만든다. WBS에 새 항목이 생기면 시트 WBS 탭에 행을 추가하고 이슈를 만들어 이슈 열에 번호를 적는다.
- `main`은 항상 빌드가 통과하는 상태로 둔다. `main`에 직접 커밋하지 않는다.
- 브랜치: `{type}/{이슈번호}-{WBS번호}-{짧은-이름}` (예: `feat/2-4.1-member-auth`). 이슈 본문의 브랜치 이름을 그대로 쓴다. WBS에 없는 작업은 WBS 번호를 빼고 `{type}/{이슈번호}-{짧은-이름}`(예: `docs/26-claude-md-split`).
- 커밋 메시지: Conventional Commits 형식에 한국어 설명과 이슈 번호. `feat: 회원가입 API 추가 (#2)`. type은 `feat`, `fix`, `refactor`, `test`, `docs`, `chore`.
- 작업을 시작하면 WBS 상태를 "진행 중"으로 바꾼다. 작업이 끝나면 PR을 만든다. PR 본문은 `.github/pull_request_template.md`를 따르고 `Closes #이슈번호`로 이슈를 연결한다. 이슈 체크리스트를 확인해 끝낸 항목에 체크한다.
- 병합은 사용자가 한다. 병합되면 이슈가 닫히고, WBS 상태를 "완료"로 바꾼다. 관련 요구사항이 모두 구현되면 요구사항 탭 상태도 바꾼다.
- 비밀값(API 키, DB 비밀번호, `.env`)은 커밋하지 않는다.
