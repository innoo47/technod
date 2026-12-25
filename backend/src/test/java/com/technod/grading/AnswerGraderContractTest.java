package com.technod.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.technod.global.error.ErrorCode;
import org.junit.jupiter.api.Test;

/** 모든 {@link AnswerGrader} 구현체가 지켜야 하는 계약(LSP). 구현체마다 이 클래스를 상속해 검증한다. */
public abstract class AnswerGraderContractTest {

	/** 채점에 성공하는 상태의 구현체. */
	protected abstract AnswerGrader succeedingGrader();

	/** 채점에 끝내 실패하는 상태의 구현체. */
	protected abstract AnswerGrader failingGrader();

	@Test
	void 성공하면_범위_안의_점수와_비어_있지_않은_피드백을_준다() {
		GradingResult result = succeedingGrader().grade(GradingFixtures.REQUEST);

		assertThat(result.score()).isBetween(0, 100);
		assertThat(result.summary()).isNotBlank();
		assertThat(result.strengths()).isNotNull();
		assertThat(result.improvements()).isNotNull();
		assertThat(result.followUpQuestion()).isNotBlank();
	}

	@Test
	void 실패는_GradingFailedException으로만_알린다() {
		AnswerGrader grader = failingGrader();

		assertThatThrownBy(() -> grader.grade(GradingFixtures.REQUEST))
				.isInstanceOfSatisfying(GradingFailedException.class,
						e -> assertThat(e.errorCode()).isEqualTo(ErrorCode.GRADING_FAILED));
	}

}
