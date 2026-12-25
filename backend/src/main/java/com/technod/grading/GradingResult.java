package com.technod.grading;

import java.util.List;

/** 채점 결과. */
public record GradingResult(int score, String summary, List<String> strengths, List<String> improvements,
		String followUpQuestion) {

	public GradingResult {
		strengths = List.copyOf(strengths);
		improvements = List.copyOf(improvements);
	}

}
