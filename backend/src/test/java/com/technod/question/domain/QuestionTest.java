package com.technod.question.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class QuestionTest {

	private final Stack java = Stack.create("Java", "컬렉션, JVM", 1);

	@Test
	void 만들면_출제_중이다() {
		Question question = Question.create(java, "java-01", "JVM 메모리 구조를 설명해 주세요.", Difficulty.EASY, "기준", "모범 답안");

		assertThat(question.isActive()).isTrue();
		assertThat(question.getStack()).isSameAs(java);
	}

	@Test
	void 숨기면_출제하지_않는다() {
		Question question = Question.create(java, "java-01", "질문", Difficulty.MEDIUM, "기준", "모범 답안");

		question.deactivate();

		assertThat(question.isActive()).isFalse();
	}

}
