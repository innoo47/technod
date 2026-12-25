package com.technod.grading.infra;

import java.util.List;
import java.util.Objects;

import com.technod.grading.GradingFailedException;
import com.technod.grading.GradingResult;

/** Claude의 출력을 검사해 채점 결과로 바꾼다. 스키마는 형식만 보장하므로 값의 범위는 여기서 확인한다. */
class GradingResultParser {

	private static final int MAX_ITEMS = 3;
	/** {@code attempt} 테이블의 총평·꼬리 질문 컬럼 길이. */
	private static final int MAX_TEXT_LENGTH = 500;

	GradingResult parse(GradingOutput output) {
		if (output.score() < 0 || output.score() > 100) {
			throw invalid("점수가 0~100을 벗어났다: " + output.score());
		}
		return new GradingResult(output.score(), text("summary", output.summary()),
				items("strengths", output.strengths()), items("improvements", output.improvements()),
				text("followUpQuestion", output.followUpQuestion()));
	}

	private String text(String field, String value) {
		if (value == null || value.isBlank()) {
			throw invalid(field + "가 비어 있다");
		}
		if (value.codePointCount(0, value.length()) <= MAX_TEXT_LENGTH) {
			return value;
		}
		return value.substring(0, value.offsetByCodePoints(0, MAX_TEXT_LENGTH));
	}

	private List<String> items(String field, List<String> values) {
		List<String> items = Objects.requireNonNullElse(values, List.<String>of()).stream()
				.filter(value -> value != null && !value.isBlank())
				.limit(MAX_ITEMS)
				.toList();
		if (items.isEmpty()) {
			throw invalid(field + "가 비어 있다");
		}
		return items;
	}

	private GradingFailedException invalid(String reason) {
		return GradingFailedException.retryable(reason, null);
	}

}
