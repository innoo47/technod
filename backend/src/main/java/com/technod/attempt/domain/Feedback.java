package com.technod.attempt.domain;

import java.util.List;

import com.technod.global.common.StringListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;

/** 채점 피드백(값 객체). 총평, 잘한 점, 보완할 점, 꼬리 질문을 하나로 다룬다. */
@Embeddable
public record Feedback(
		@Column(name = "feedback_summary", nullable = false, length = 500)
		String summary,

		@Convert(converter = StringListConverter.class)
		@Column(name = "feedback_strengths", nullable = false, columnDefinition = "text")
		List<String> strengths,

		@Convert(converter = StringListConverter.class)
		@Column(name = "feedback_improvements", nullable = false, columnDefinition = "text")
		List<String> improvements,

		@Column(name = "follow_up_question", nullable = false, length = 500)
		String followUpQuestion) {

	public Feedback {
		strengths = List.copyOf(strengths);
		improvements = List.copyOf(improvements);
	}

}
