---
paths:
  - "frontend/**"
---

# 프론트엔드 기술 스택

- 프론트엔드: TypeScript, React 19, Vite 8, React Router 8(data mode: `createBrowserRouter` + `RouterProvider`), axios, oxlint
  - React Router 8은 `react-router` 패키지 하나를 쓴다(`react-router-dom` 아님). `RouterProvider`는 `react-router/dom`에서 가져온다.
  - 템플릿은 `npm create vite@latest frontend -- --template react-ts`로 만들었다.
