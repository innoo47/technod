package com.technod.learning.domain;

import java.util.List;

import com.technod.question.domain.Question;

/** 본문에 연결되는 것들. 순서가 곧 화면에 나오는 순서다. */
public record LessonRelations(List<Lesson> basics, List<Quiz> quizzes, List<Question> questions) {
}
