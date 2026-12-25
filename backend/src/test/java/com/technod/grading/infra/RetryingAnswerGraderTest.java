package com.technod.grading.infra;

import static com.technod.grading.GradingFixtures.REQUEST;
import static com.technod.grading.GradingFixtures.RESULT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.technod.grading.AnswerGrader;
import com.technod.grading.AnswerGraderContractTest;
import com.technod.grading.FakeAnswerGrader;
import com.technod.grading.GradingFailedException;
import org.junit.jupiter.api.Test;

class RetryingAnswerGraderTest extends AnswerGraderContractTest {

	final GradingFailedException invalidResponse = GradingFailedException.retryable("응답이 잘렸다", null);
	final GradingFailedException refused = GradingFailedException.fatal("거절", null);

	@Override
	protected AnswerGrader succeedingGrader() {
		return new RetryingAnswerGrader(new FakeAnswerGrader());
	}

	@Override
	protected AnswerGrader failingGrader() {
		return new RetryingAnswerGrader(new FakeAnswerGrader().thenThrow(refused));
	}

	@Test
	void 응답이_잘못되면_같은_요청으로_한_번_더_채점한다() {
		FakeAnswerGrader delegate = new FakeAnswerGrader().thenThrow(invalidResponse).thenReturn(RESULT);

		assertThat(new RetryingAnswerGrader(delegate).grade(REQUEST)).isEqualTo(RESULT);
		assertThat(delegate.requests()).containsExactly(REQUEST, REQUEST);
	}

	@Test
	void 두_번째도_실패하면_더_시도하지_않는다() {
		FakeAnswerGrader delegate = new FakeAnswerGrader().thenThrow(invalidResponse).thenThrow(invalidResponse);
		RetryingAnswerGrader grader = new RetryingAnswerGrader(delegate);

		assertThatThrownBy(() -> grader.grade(REQUEST)).isSameAs(invalidResponse);
		assertThat(delegate.requests()).hasSize(2);
	}

	@Test
	void 거절이나_호출_실패는_다시_시도하지_않는다() {
		FakeAnswerGrader delegate = new FakeAnswerGrader().thenThrow(refused);
		RetryingAnswerGrader grader = new RetryingAnswerGrader(delegate);

		assertThatThrownBy(() -> grader.grade(REQUEST)).isSameAs(refused);
		assertThat(delegate.requests()).hasSize(1);
	}

}
