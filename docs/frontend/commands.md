---
paths:
  - "frontend/**"
---

# 프론트엔드 명령어 (frontend/)

| 목적 | 명령 |
|---|---|
| 의존성 설치 | `npm install` |
| 개발 서버 (http://localhost:5173) | `npm run dev` |
| 타입 검사 + 빌드 | `npm run build` |
| 린트 (oxlint) | `npm run lint` |

- 개발 서버는 `/api` 요청을 `http://localhost:8080`(백엔드 `./gradlew bootRun`)으로 넘긴다(`vite.config.ts`의 `server.proxy`). 백엔드가 꺼져 있으면 `/api` 요청은 502가 된다.
- 작업을 끝내면 `npm run build`와 `npm run lint`가 통과하는지 확인한다.
