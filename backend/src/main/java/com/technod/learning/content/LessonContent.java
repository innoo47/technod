package com.technod.learning.content;

import java.util.List;
import java.util.Objects;

import com.technod.learning.domain.LessonType;

/** 해석한 콘텐츠 파일 하나. 형식만 맞는 상태이고, 값은 {@link LessonContentValidator}가 검사한다. */
public record LessonContent(String path, String slug, String hash, String stack, LessonType type, String unit,
		Integer order, String title, String summary, List<String> basics, List<String> questions,
		List<QuizContent> quizzes, String body) {

	public LessonContent {
		basics = Objects.requireNonNullElse(basics, List.of());
		questions = Objects.requireNonNullElse(questions, List.of());
		quizzes = Objects.requireNonNullElse(quizzes, List.of());
	}

	boolean isMain() {
		return type == LessonType.MAIN;
	}

}
