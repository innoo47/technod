package com.technod.learning.dto;

import java.util.List;

import com.technod.learning.domain.Quiz;
import com.technod.learning.domain.QuizResult;

/** 확인 문제 채점 결과. {@code completed}는 이번에 틀렸어도 전에 완료했으면 true다. */
public record QuizSubmissionResponse(List<Result> results, boolean completed) {

	/** 맞은 문제는 설명만, 틀린 문제는 힌트와 추천 기초만 채운다. 정답 번호는 알려 주지 않는다. */
	public record Result(boolean correct, String explanation, String hint, String basicSlug) {

		static Result from(QuizResult result) {
			Quiz quiz = result.quiz();
			return result.correct()
					? new Result(true, quiz.getCorrectExplanation(), null, null)
					: new Result(false, null, quiz.getHint(), quiz.getBasic().getSlug());
		}

	}

	public static QuizSubmissionResponse of(List<QuizResult> results, boolean completed) {
		return new QuizSubmissionResponse(results.stream().map(Result::from).toList(), completed);
	}

}
