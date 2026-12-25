package com.technod.learning;

import java.util.List;

import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.Quiz;
import com.technod.question.domain.Stack;

/** 학습 테스트에서 함께 쓰는 값. */
public final class LearningFixtures {

	public static final String HASH = "a".repeat(64);

	private LearningFixtures() {
	}

	public static Lesson main(Stack stack, String slug, int order) {
		return Lesson.main(stack, slug, "스레드", order, slug + " 제목", "요약", "본문", HASH);
	}

	public static Lesson basic(Stack stack, String slug) {
		return Lesson.basic(stack, slug, slug + " 제목", "요약", "기초 본문", HASH);
	}

	/** 보기가 3개인 확인 문제. */
	public static Quiz quiz(int answer, Lesson basic) {
		return Quiz.create("문제", List.of("하나", "둘", "셋"), answer, "맞은 이유", "힌트", basic);
	}

}
