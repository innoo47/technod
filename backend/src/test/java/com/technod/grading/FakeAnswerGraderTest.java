package com.technod.grading;

class FakeAnswerGraderTest extends AnswerGraderContractTest {

	@Override
	protected AnswerGrader succeedingGrader() {
		return new FakeAnswerGrader();
	}

	@Override
	protected AnswerGrader failingGrader() {
		return new FakeAnswerGrader().thenThrow(GradingFailedException.fatal("실패", null));
	}

}
