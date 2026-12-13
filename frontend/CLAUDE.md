# TechNod 프론트엔드 규칙

루트 `CLAUDE.md`(개요, 결정 사항, 작업 방식, Git)와 함께 적용한다. API 응답·오류 형식은 `.claude/rules/api.md`에 있다.

## 기술 스택

- 프론트엔드: React(Vite), React Router, axios

## 규칙

- 폴더: `src/app`(라우터, 로그인 상태), `src/shared`(api, ui, lib), `src/features/{auth,practice,history,mypage}`. 여러 기능이 함께 쓰는 것만 `shared`로 올린다.
- axios 인터셉터 한곳에서 `TOKEN_EXPIRED` → 재발급 → 원래 요청 재시도를 처리한다. 동시에 여러 401이 와도 재발급은 한 번만 한다. 앱 시작 시 재발급을 한 번 불러 로그인 상태를 복구한다.
- 로그인 만료로 화면을 옮겨도 작성 중인 답변은 sessionStorage에 보관해 잃지 않는다.
- 디자인은 `design/prototype.html`을 따른다: 흰 바탕, 포인트 색 초록 `#1A7F47` 하나, 오류만 빨강 `#B93A2A`, IBM Plex Sans KR, 본문 폭 720px 왼쪽 정렬, 헤더는 전체 폭. 꾸밈용 장식(흘러가는 문구, 가짜 통계 등)을 넣지 않는다.
- 화면 문구는 한국어 해요체. 오류 문구는 무엇이 잘못됐고 어떻게 하면 되는지 말한다.
