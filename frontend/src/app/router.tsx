import { createBrowserRouter } from 'react-router'
import { RootLayout } from './RootLayout'

/** 화면별 경로는 WBS 5.x에서 각 기능을 만들 때 추가한다. */
export const router = createBrowserRouter([
  {
    path: '/',
    Component: RootLayout,
    children: [{ index: true, Component: () => <h1>TechNod</h1> }],
  },
])
