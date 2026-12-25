package com.technod.attempt.dto;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

import com.technod.attempt.domain.Attempt;
import com.technod.attempt.domain.Feedback;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;

/** 풀이 상세. 질문, 내 답변, 채점 결과를 한 번에 보여 준다. */
public record AttemptDetailResponse(Long id, Long questionId, String stackName, Difficulty difficulty,
		String question, String answer, int score, String summary, List<String> strengths, List<String> improvements,
		String followUpQuestion, String modelAnswer, OffsetDateTime createdAt) {

	public static AttemptDetailResponse of(Attempt attempt, ZoneId zone) {
		Question question = attempt.getQuestion();
		Feedback feedback = attempt.getFeedback();
		return new AttemptDetailResponse(attempt.getId(), question.getId(), question.getStack().getName(),
				question.getDifficulty(), question.getContent(), attempt.getAnswer(), attempt.getScore().value(),
				feedback.summary(), feedback.strengths(), feedback.improvements(), feedback.followUpQuestion(),
				question.getModelAnswer(), attempt.getCreatedAt().atZone(zone).toOffsetDateTime());
	}

}
