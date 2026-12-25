package com.technod.attempt.dto;

import com.technod.attempt.domain.Attempt;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitAnswerRequest(
		@NotNull(message = "질문을 선택해 주세요.")
		Long questionId,

		@NotBlank(message = "답변을 입력해 주세요.")
		@Size(max = Attempt.ANSWER_MAX_LENGTH, message = "답변은 {max}자까지 쓸 수 있어요.")
		String answer) {
}
