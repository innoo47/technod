package com.technod.grading;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;

/** 채점하지 못했음을 알리는 예외. 다시 채점하면 나아질 수 있는 실패인지 함께 알려 준다. */
public class GradingFailedException extends BusinessException {

	private final boolean retryable;

	private GradingFailedException(String reason, Throwable cause, boolean retryable) {
		super(ErrorCode.GRADING_FAILED, reason, cause);
		this.retryable = retryable;
	}

	/** 응답이 잘렸거나 값이 잘못된 경우. */
	public static GradingFailedException retryable(String reason, Throwable cause) {
		return new GradingFailedException(reason, cause, true);
	}

	/** 거절, 시간 초과, 호출 실패처럼 바로 포기할 경우. */
	public static GradingFailedException fatal(String reason, Throwable cause) {
		return new GradingFailedException(reason, cause, false);
	}

	public boolean isRetryable() {
		return retryable;
	}

}
