# 설계 문서와 문서 동기화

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
| 학습 기능 설계 (WBS 9단계) | `design/learning-design.md`, 목업 `design/learning-mockup.html` |
| 디자인 시안 (실행 가능한 HTML) | `design/prototype.html`, 아이콘 `design/technod-icon.svg` |

## 문서 동기화

구현하면서 위 문서에 적힌 내용이 바뀌거나 추가되거나 빠지면, 같은 작업 안에서 해당 문서도 고친다. 코드와 문서가 어긋난 채로 작업을 끝내지 않는다.

| 바뀐 것 | 고칠 문서 |
|---|---|
| 범위, 결정 사항, 설정값(`technod.*`), 구현 규칙 | 기획 개요, 해당 규칙 파일(`docs/` 아래, 목록은 `CLAUDE.md`) |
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
