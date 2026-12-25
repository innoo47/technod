package com.technod.grading.infra;

import com.technod.grading.AnswerGrader;
import com.technod.grading.GradingFailedException;
import com.technod.grading.GradingRequest;
import com.technod.grading.GradingResult;
import lombok.extern.slf4j.Slf4j;

/**
 * 다른 채점기를 감싸 한 번의 재시도를 덧붙인다(데코레이터).
 * 응답이 잘리거나 값이 잘못된 실패만 다시 채점한다. 통신 오류 재시도는 SDK가 맡는다.
 */
@Slf4j
class RetryingAnswerGrader implements AnswerGrader {

	private final AnswerGrader delegate;

	RetryingAnswerGrader(AnswerGrader delegate) {
		this.delegate = delegate;
	}

	@Override
	public GradingResult grade(GradingRequest request) {
		try {
			return delegate.grade(request);
		}
		catch (GradingFailedException e) {
			if (!e.isRetryable()) {
				throw e;
			}
			log.warn("채점 응답이 잘못되어 한 번 더 채점한다: {}", e.getMessage());
			return delegate.grade(request);
		}
	}

}
