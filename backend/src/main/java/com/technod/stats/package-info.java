/**
 * 기록·통계 조회. 읽기 전용이다.
 *
 * <p>{@code attempt}와 {@code question}의 데이터를 집계만 하고, 반대 방향 참조는 없다.
 * 집계 쿼리는 저장용 리포지토리와 분리한 {@code StatsQueryRepository}에 모은다(ISP).
 */
package com.technod.stats;
