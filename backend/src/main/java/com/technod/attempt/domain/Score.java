package com.technod.attempt.domain;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** 채점 점수(값 객체). 0~100을 벗어난 점수는 만들 수 없다. DB에도 같은 제약을 둔다. */
@Embeddable
public record Score(
		@Column(name = "score", nullable = false, columnDefinition = "tinyint",
				check = @CheckConstraint(name = "ck_attempt_score", constraint = "score between 0 and 100"))
		int value) {

	private static final int MIN = 0;
	private static final int MAX = 100;

	public Score {
		if (value < MIN || value > MAX) {
			throw new IllegalArgumentException("점수는 0~100이어야 한다: " + value);
		}
	}

	public static Score of(int value) {
		return new Score(value);
	}

	public boolean isBelow(int threshold) {
		return value < threshold;
	}

}
