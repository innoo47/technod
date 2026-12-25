# TechNod

신입 웹 개발자 준비생이 기술 스택을 학습하고, 면접 질문에 서술형으로 답해 Claude API로 점수·피드백·꼬리 질문을 받는 웹 서비스입니다. 개인 학습 프로젝트이며, **OOP·아키텍처·유지보수 연습**이 이 프로젝트의 목적입니다. 코드를 쓸 때는 기능이 동작하는 것만큼 아래 설계 규칙을 지키는 것을 중요하게 봅니다.

## 규칙 문서 (`docs/`)

프로젝트 규칙은 주제별로 `docs/`에 나눠 둔다. `.claude/rules/docs`가 `docs/`를 가리키는 심볼릭 링크라서 Claude Code가 규칙 파일로 읽는다. `paths`가 없는 파일은 세션 시작 때, `paths`가 있는 파일은 맞는 경로의 파일을 읽거나 고칠 때 읽힌다.

| 파일 | 내용 | 읽히는 때 |
|---|---|---|
| `docs/project/design-docs.md` | 설계 문서 위치, 문서 동기화 | 항상 |
| `docs/project/tech-stack.md` | 기술 스택 요약, 라이브러리 문서 확인 | 항상 |
| `docs/project/decisions.md` | 도메인 규칙과 결정 사항(`technod.*` 설정값) | 항상 |
| `docs/project/workflow.md` | 작업 방식 (WBS, 범위, 점검) | 항상 |
| `docs/project/git.md` | Git 규칙 (이슈, 브랜치, 커밋, PR) | 항상 |
| `docs/backend/tech-stack.md` | 백엔드 기술 스택 | `backend/` |
| `docs/backend/commands.md` | 빌드·실행 명령어, 설정 파일 | `backend/` |
| `docs/backend/architecture.md` | 패키지, 의존 규칙, SOLID·패턴, 계층 책임 | `backend/src/` |
| `docs/backend/db.md` | DB 규칙 | domain·repository, resources |
| `docs/backend/seed-data.md` | 초기 데이터(질문) 작성 규칙 | `backend/src/main/resources/db/seed/` |
| `docs/backend/learning-content.md` | 학습 콘텐츠(Markdown) 작성 규칙 | `backend/src/main/resources/content/` |
| `docs/backend/testing.md` | 테스트 규칙 | `backend/src/test/`, `build.gradle` |
| `docs/backend/api.md` | API 규칙 | controller·dto·global, `frontend/src/` |
| `docs/backend/grading.md` | AI 채점 규칙 | grading·attempt, `application*.yml` |
| `docs/frontend/tech-stack.md` | 프론트엔드 기술 스택 | `frontend/` |
| `docs/frontend/commands.md` | 개발 서버·빌드·린트 명령어, 프록시 | `frontend/` |
| `docs/frontend/conventions.md` | 프론트엔드 규칙 | `frontend/` |

- 작업에 필요한 규칙 파일이 아직 읽히지 않았으면(예: 코드를 건드리기 전에 설계를 논의할 때) 위 표에서 찾아 직접 읽는다.
- `docs/` 안의 `.md`는 모두 규칙 파일로 읽힌다. 규칙이 아닌 문서는 `docs/`에 두지 않는다. 새 규칙 파일에는 필요한 경우 `paths`를 붙여 필요할 때만 읽히게 한다.
- 규칙을 고칠 때는 그 내용이 있는 파일 한곳만 고치고, 파일을 추가·삭제하면 이 표도 고친다.

## 폴더 구조

`~/Desktop/Dev/SubProject`는 사이드 프로젝트를 모아 두는 폴더이고, TechNod는 그 안의 `technod/`에서 진행한다. Claude Code도 `technod/`에서 실행한다.

```
technod/
├── CLAUDE.md          개요와 규칙 문서 목록
├── .claude/rules/docs → ../../docs (심볼릭 링크)
├── docs/              규칙 문서 (project / backend / frontend)
├── design/            디자인 시안과 기능 설계 (시안 수정 시 화면설계서와 맞춘다)
├── backend/           Spring Boot (com.technod)
└── frontend/          React (Vite, TypeScript)
```
