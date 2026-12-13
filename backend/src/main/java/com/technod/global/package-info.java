/**
 * 여러 도메인이 함께 쓰는 설정과 공통 기능.
 *
 * <ul>
 *   <li>config: 보안, 웹, Claude 설정</li>
 *   <li>security: JWT 발급·검증, {@code @LoginMember}</li>
 *   <li>error: {@code ErrorCode}, {@code BusinessException}, {@code GlobalExceptionHandler}</li>
 *   <li>storage: {@code FileStorage} 인터페이스와 로컬·S3 구현체</li>
 *   <li>common: {@code BaseTimeEntity}</li>
 * </ul>
 *
 * <p>모든 도메인 패키지가 이 패키지에 의존할 수 있고, 이 패키지는 도메인 패키지에 의존하지 않는다.
 */
package com.technod.global;
