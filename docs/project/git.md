# Git 규칙 (GitHub Flow + 이슈)

- 저장소: [innoo47/technod](https://github.com/innoo47/technod) (공개). 루트(`technod/`)가 저장소 루트다.
- 모든 작업은 GitHub 이슈에서 시작한다. WBS 항목 하나가 이슈 하나다(제목 `[WBS 4.1] ...`, 라벨·마일스톤은 단계 이름). 이슈 본문에 할 일 체크리스트, 관련 FR/NFR, 화면, 참고 문서, 브랜치 이름이 있다.
- WBS에 없는 작업(버그, 문서 정리 등)도 먼저 이슈를 만든다. WBS에 새 항목이 생기면 시트 WBS 탭에 행을 추가하고 이슈를 만들어 이슈 열에 번호를 적는다.
- `main`은 항상 빌드가 통과하는 상태로 둔다. `main`에 직접 커밋하지 않는다.
- 브랜치: `{type}/{이슈번호}-{WBS번호}-{짧은-이름}` (예: `feat/2-4.1-member-auth`). 이슈 본문의 브랜치 이름을 그대로 쓴다. WBS에 없는 작업은 WBS 번호를 빼고 `{type}/{이슈번호}-{짧은-이름}`(예: `docs/26-claude-md-split`).
- 커밋 메시지: Conventional Commits 형식에 한국어 설명과 이슈 번호. `feat: 회원가입 API 추가 (#2)`. type은 `feat`, `fix`, `refactor`, `test`, `docs`, `chore`.
- 작업을 시작하면 WBS 상태를 "진행 중"으로 바꾼다. 작업이 끝나면 커밋까지 하고, **PR을 올리기 전에 사용자에게 올릴지 묻는다.** 동의를 받으면 브랜치를 push하고 PR을 만든다. PR 본문은 `.github/pull_request_template.md`를 따르고 `Closes #이슈번호`로 이슈를 연결한다.
- 병합은 사용자가 한다. 병합되면 아래를 모두 한다.
  1. 로컬 `main`을 최신으로 받는다(`git switch main && git pull`).
  2. 작업 브랜치를 로컬과 원격에서 모두 지운다(`git branch -d {브랜치}`, `git push origin --delete {브랜치}`).
  3. 이슈 체크리스트에서 끝낸 항목에 체크한다(이슈는 `Closes`로 자동으로 닫힌다).
  4. WBS 상태를 "완료"로 바꾼다. 관련 요구사항이 모두 구현되면 요구사항 탭 상태도 바꾼다.
- 비밀값(API 키, DB 비밀번호, `.env`)은 커밋하지 않는다.
