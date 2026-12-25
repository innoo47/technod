package com.technod.learning.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonRelations;
import com.technod.learning.domain.Quiz;
import com.technod.learning.repository.LessonRepository;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import com.technod.question.repository.QuestionRepository;
import com.technod.question.repository.StackRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 콘텐츠 파일을 DB에 반영한다. 오류가 하나라도 있으면 아무것도 바꾸지 않는다. */
@Component
public class LessonImporter {

	private final ContentSource contentSource;
	private final LessonContentParser parser;
	private final LessonContentValidator validator;
	private final LessonRepository lessonRepository;
	private final StackRepository stackRepository;
	private final QuestionRepository questionRepository;

	public LessonImporter(ContentSource contentSource, LessonContentParser parser, LessonContentValidator validator,
			LessonRepository lessonRepository, StackRepository stackRepository,
			QuestionRepository questionRepository) {
		this.contentSource = contentSource;
		this.parser = parser;
		this.validator = validator;
		this.lessonRepository = lessonRepository;
		this.stackRepository = stackRepository;
		this.questionRepository = questionRepository;
	}

	/** 새 글은 만들고, 바뀐 글은 고치고, 파일이 없어진 글은 숨긴다. */
	@Transactional
	public ImportSummary importAll() {
		List<String> errors = new ArrayList<>();
		List<LessonContent> contents = parseAll(errors);
		Map<String, Stack> stacks = byKey(stackRepository.findAll(), Stack::getName);
		Map<String, Question> questions = findQuestions(contents);
		errors.addAll(validator.validate(contents, stacks.keySet(), questions.keySet()));
		if (!errors.isEmpty()) {
			throw new InvalidContentException(errors);
		}
		Map<String, Lesson> lessons = byKey(lessonRepository.findAll(), Lesson::getSlug);
		checkNotEmptied(contents, lessons);
		return apply(contents, lessons, stacks, questions);
	}

	private List<LessonContent> parseAll(List<String> errors) {
		List<LessonContent> contents = new ArrayList<>();
		for (ContentFile file : contentSource.readAll()) {
			try {
				contents.add(parser.parse(file));
			} catch (InvalidContentException e) {
				errors.addAll(e.errors());
			}
		}
		return contents;
	}

	private Map<String, Question> findQuestions(List<LessonContent> contents) {
		Set<String> codes = contents.stream().flatMap(content -> content.questions().stream())
				.collect(Collectors.toSet());
		return byKey(questionRepository.findAllByCodeIn(codes), Question::getCode);
	}

	/** 경로를 잘못 설정하면 파일이 0개로 읽힌다. 그때 모든 글이 숨겨지는 것을 막는다. */
	private void checkNotEmptied(List<LessonContent> contents, Map<String, Lesson> lessons) {
		if (contents.isEmpty() && lessons.values().stream().anyMatch(Lesson::isActive)) {
			throw new InvalidContentException(
					List.of("콘텐츠 파일이 하나도 없다. technod.learning.content-location을 확인한다"));
		}
	}

	private ImportSummary apply(List<LessonContent> contents, Map<String, Lesson> lessons,
			Map<String, Stack> stacks, Map<String, Question> questions) {
		int created = 0;
		int unchanged = 0;
		List<LessonContent> changed = new ArrayList<>();
		// 서로 연결하려면 모든 글이 먼저 있어야 하므로 두 단계로 나눈다
		for (LessonContent content : contents) {
			Lesson lesson = lessons.get(content.slug());
			if (lesson == null) {
				lessons.put(content.slug(), lessonRepository.save(create(content, stacks.get(content.stack()))));
				created++;
				changed.add(content);
			} else if (lesson.isUpToDate(content.hash())) {
				unchanged++;
			} else {
				update(lesson, content, stacks.get(content.stack()));
				changed.add(content);
			}
		}
		for (LessonContent content : changed) {
			lessons.get(content.slug()).replaceRelations(relations(content, lessons, questions));
		}
		return new ImportSummary(created, changed.size() - created, unchanged, hideRemoved(contents, lessons));
	}

	private Lesson create(LessonContent content, Stack stack) {
		return content.isMain()
				? Lesson.main(stack, content.slug(), content.unit(), content.order(), content.title(),
						content.summary(), content.body(), content.hash())
				: Lesson.basic(stack, content.slug(), content.title(), content.summary(), content.body(),
						content.hash());
	}

	private void update(Lesson lesson, LessonContent content, Stack stack) {
		if (content.isMain()) {
			lesson.updateAsMain(stack, content.unit(), content.order(), content.title(), content.summary(),
					content.body(), content.hash());
		} else {
			lesson.updateAsBasic(stack, content.title(), content.summary(), content.body(), content.hash());
		}
	}

	private LessonRelations relations(LessonContent content, Map<String, Lesson> lessons,
			Map<String, Question> questions) {
		return new LessonRelations(
				content.basics().stream().map(lessons::get).toList(),
				content.quizzes().stream()
						.map(quiz -> Quiz.create(quiz.question(), quiz.options(), quiz.answer(), quiz.correct(),
								quiz.hint(), lessons.get(quiz.basic())))
						.toList(),
				content.questions().stream().map(questions::get).toList());
	}

	private int hideRemoved(List<LessonContent> contents, Map<String, Lesson> lessons) {
		Set<String> slugs = contents.stream().map(LessonContent::slug).collect(Collectors.toSet());
		List<Lesson> removed = lessons.values().stream()
				.filter(lesson -> lesson.isActive() && !slugs.contains(lesson.getSlug()))
				.toList();
		removed.forEach(Lesson::deactivate);
		return removed.size();
	}

	private static <T> Map<String, T> byKey(List<T> values, Function<T, String> key) {
		return values.stream().collect(Collectors.toMap(key, Function.identity()));
	}

}
