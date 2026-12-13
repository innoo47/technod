import axios from 'axios'

/**
 * 모든 API 호출이 쓰는 axios 인스턴스.
 * 개발 서버는 /api 요청을 백엔드로 넘긴다(vite.config.ts의 proxy).
 * refresh token은 HttpOnly 쿠키라서 withCredentials로 함께 보낸다.
 * 토큰 만료 처리 인터셉터는 WBS 5.1에서 이 파일에 추가한다.
 */
export const apiClient = axios.create({
  baseURL: '/api',
  withCredentials: true,
})

/**
 * 백엔드 오류 응답 형식 `{ code, message }`.
 * 입력 검증 오류의 `errors` 배열 항목 형식은 WBS 4.7에서 정한 뒤 추가한다.
 */
export interface ApiError {
  code: string
  message: string
}

/** 목록 응답 형식 `{ content, page, size, hasNext }` */
export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  hasNext: boolean
}
