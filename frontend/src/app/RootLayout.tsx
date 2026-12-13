import { Outlet } from 'react-router'

/** 공통 레이아웃. 전체 폭 헤더와 로그인 상태 표시는 WBS 5.1에서 만든다. */
export function RootLayout() {
  return (
    <main>
      <Outlet />
    </main>
  )
}
