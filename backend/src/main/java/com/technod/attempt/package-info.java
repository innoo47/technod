/**
 * 답변 제출, 채점 요청, 풀이 기록, 오답 노트.
 *
 * <p>{@code question}과 {@code grading}에 의존하고, 회원은 {@code Long memberId}로만 참조한다.
 * 점수({@code Score})와 피드백({@code Feedback})은 값 객체이며, 오답 판단은 {@code Attempt}가 맡는다.
 */
package com.technod.attempt;
