package com.technod.learning.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** 확인 문제의 답. 문제 순서대로 고른 보기 번호(1부터)를 담는다. */
public record QuizSubmissionRequest(
		@NotEmpty(message = "모든 문제에 답해 주세요.")
		List<@NotNull(message = "모든 문제에 답해 주세요.") Integer> answers) {
}
