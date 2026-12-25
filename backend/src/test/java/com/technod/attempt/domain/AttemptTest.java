package com.technod.attempt.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.technod.grading.GradingFixtures;
import com.technod.grading.GradingResult;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import org.junit.jupiter.api.Test;

class AttemptTest {

	private final Question question = Question.create(Stack.create("Java", "컬렉션, JVM", 1), "java-01", "질문",
			Difficulty.MEDIUM, "기준", "모범 답안");

	@Test
	void 채점_결과를_점수와_피드백으로_담는다() {
		GradingResult result = GradingFixtures.RESULT;

		Attempt attempt = Attempt.create(1L, question, "내 답변", result);

		assertThat(attempt.getMemberId()).isEqualTo(1L);
		assertThat(attempt.getQuestion()).isSameAs(question);
		assertThat(attempt.getAnswer()).isEqualTo("내 답변");
		assertThat(attempt.getScore()).isEqualTo(Score.of(result.score()));
		assertThat(attempt.getFeedback()).isEqualTo(new Feedback(result.summary(), result.strengths(),
				result.improvements(), result.followUpQuestion()));
	}

	@Test
	void 기준_점수_미만이면_오답이다() {
		assertThat(scored(69).isWrong(70)).isTrue();
		assertThat(scored(70).isWrong(70)).isFalse();
	}

	private Attempt scored(int score) {
		return Attempt.create(1L, question, "내 답변",
				new GradingResult(score, "총평", List.of("장점"), List.of("보완"), "꼬리 질문"));
	}

}
