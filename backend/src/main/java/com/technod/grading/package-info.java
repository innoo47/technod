/**
 * AI 채점. 외부에 API로 열지 않는 내부 모듈이다.
 *
 * <p>{@code AnswerGrader} 인터페이스(전략) 뒤에 Claude 구현체(어댑터)와 재시도(데코레이터)를 둔다.
 * 다른 도메인을 모르며, 필요한 값은 {@code GradingRequest}로만 받는다.
 */
package com.technod.grading;
