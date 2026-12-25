# Notion 섹션 지도

Notion 문서를 다시 읽지 않고 고치기 위한 목차다(`docs/project/workflow.md` "토큰 절약"). 섹션을 추가·삭제하면 여기도 고친다. 규칙 파일이 아니라서 자동으로 읽히지 않는다. Notion을 고칠 때만 읽는다.

## 기획 개요 `4262bf4d572681d1879dce45bd00b59e`
대상과 목표 / 학습·면접 스택 / MVP 범위 / 학습 기능 / 사용자 흐름 / 기술 스택(표: 영역 | 선택) / 아키텍처 / 디자인 방향 (추천안) / 관련 문서 / 결정 사항(`- [x]` 목록) / 하위 페이지 4개

## 아키텍처·패키지 설계 `42d2bf4d5726819cab14faf188a6dd98`
설계 원칙 / SOLID 적용(표) / 디자인 패턴(표, 클래스 다이어그램) / 패키지 의존 관계(mermaid) / 패키지 구조(```txt 트리, 줄 형식 `│   ├── controller    ...`) / 계층별 책임 / 도메인 모델(mermaid) / 채점 흐름 / 채점 인터페이스 / 공통 처리 (global)(표: 영역 | 설계) / 프론트엔드 구조 (React) / 테스트 전략 / 결정 사항(표)

## ERD 설계 `42d2bf4d5726813ea82aed4c11a07334`
ERD(mermaid) / 테이블 정의: member, refresh_token, stack, question, attempt, 학습 테이블 5개(lesson, lesson_basic, quiz, lesson_question, lesson_progress)(각 표: 컬럼 | 타입 | 제약 | 설명) / 주요 조회 / 삭제와 무결성 / 객체와 테이블 연결 / 결정 사항

## REST API 설계 `42d2bf4d5726816da888edb7f5988b93`
공통 규칙(표) / 엔드포인트 목록(표: 메서드 | 경로 | 설명 | 인증 | 화면 | 요구사항) / 인증 (AuthController): signup, login, reissue, logout / 회원 (MemberController)(표) / 질문 (StackController, QuestionController) / 풀이 (AttemptController) / 학습 (LessonController) / 통계 (StatsController) / 오류 코드(표: code | HTTP | message, 행 형식 `| STACK\_NOT\_FOUND | 404 | ... |`) / 프론트엔드 인증 흐름 / 설계 원칙과의 연결 / 확장 단계에서 추가할 API

## AI 채점 프롬프트·응답 형식 설계 `42d2bf4d572681adb42cc77494c8acf8`
호출 설정(표: 항목 | 값 | 이유) / 프롬프트 구성: system 프롬프트, user 메시지 템플릿 / 채점 기준 작성 형식 / 응답 스키마 / 실패 처리(표) / 비용과 응답 시간 (추정) / 품질 검증 (WBS 6.2) / 설정값 / 구현하면서 확인한 것

## 쓸 때 주의
- `member.id` 같은 이름은 Notion이 자동 링크로 바꾸므로 `<code>`로 감싼다.
- 표 안의 밑줄은 `\_`로 이스케이프돼 있다(예: `INVALID\_INPUT`).
