package com.technod.learning.dto;

import java.util.List;

import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.Quiz;
import com.technod.question.domain.Question;

/** 학습 본문 화면. {@code body}는 Markdown 원문이고 화면이 그린다. {@code next}는 마지막 본문이면 null이다. */
public record LessonResponse(String slug, Long stackId, String stackName, String unit, String title, String summary,
		String body, boolean completed, List<Basic> basics, List<QuizItem> quizzes, List<RelatedQuestion> questions,
		NextLesson next) {

	/** 본문 안에 펼쳐 보는 기초. */
	public record Basic(String slug, String title, String body) {

		static Basic from(Lesson basic) {
			return new Basic(basic.getSlug(), basic.getTitle(), basic.getBody());
		}

	}

	/** 확인 문제. 정답, 설명, 힌트 필드는 일부러 두지 않는다. 답을 제출해야 알 수 있다. */
	public record QuizItem(String question, List<String> options) {

		static QuizItem from(Quiz quiz) {
			return new QuizItem(quiz.getQuestion(), quiz.getOptions());
		}

	}

	/** 관련 면접 질문. 채점 기준과 모범 답안은 두지 않는다(NFR-04). */
	public record RelatedQuestion(Long id, String content) {

		static RelatedQuestion from(Question question) {
			return new RelatedQuestion(question.getId(), question.getContent());
		}

	}

	/** 같은 스택의 다음 본문. */
	public record NextLesson(String slug, String title) {

		static NextLesson from(Lesson lesson) {
			return new NextLesson(lesson.getSlug(), lesson.getTitle());
		}

	}

	/** 출제를 멈춘 면접 질문은 풀 수 없으므로 뺀다. */
	public static LessonResponse of(Lesson lesson, boolean completed, Lesson next) {
		return new LessonResponse(lesson.getSlug(), lesson.getStack().getId(), lesson.getStack().getName(),
				lesson.getUnit(), lesson.getTitle(), lesson.getSummary(), lesson.getBody(), completed,
				lesson.getBasics().stream().map(Basic::from).toList(),
				lesson.getQuizzes().stream().map(QuizItem::from).toList(),
				lesson.getQuestions().stream().filter(Question::isActive).map(RelatedQuestion::from).toList(),
				next == null ? null : NextLesson.from(next));
	}

}
