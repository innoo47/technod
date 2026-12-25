package com.technod.grading;

/**
 * 답변 채점기(전략). 서비스는 이 인터페이스에만 의존한다(DIP).
 *
 * <p>구현체가 지킬 계약(LSP): 점수는 0~100, 목록은 null이 아니며, 실패는 {@link GradingFailedException}으로만 알린다.
 */
public interface AnswerGrader {

	GradingResult grade(GradingRequest request);

}
