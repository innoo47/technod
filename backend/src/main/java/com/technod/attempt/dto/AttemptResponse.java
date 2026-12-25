package com.technod.attempt.dto;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import com.technod.attempt.domain.Attempt;
import com.technod.attempt.domain.Feedback;

/** 답변 제출 직후의 채점 결과. 모범 답안은 이 응답에서 처음 내려간다(NFR-04). */
public record AttemptResponse(Long id, Long questionId, int score, String summary, List<String> strengths,
		List<String> improvements, String followUpQuestion, String modelAnswer, boolean wrongNote,
		OffsetDateTime createdAt) {

	public static AttemptResponse of(Attempt attempt, boolean wrongNote, ZoneId zone) {
		Feedback feedback = attempt.getFeedback();
		return new AttemptResponse(attempt.getId(), attempt.getQuestion().getId(), attempt.getScore().value(),
				feedback.summary(), feedback.strengths(), feedback.improvements(), feedback.followUpQuestion(),
				attempt.getQuestion().getModelAnswer(), wrongNote,
				attempt.getCreatedAt().atZone(zone).toOffsetDateTime());
	}

}
