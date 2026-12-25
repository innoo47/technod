package com.technod.learning.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.util.List;

import com.technod.global.config.JpaConfig;
import com.technod.global.config.TimeConfig;
import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonProgress;
import com.technod.learning.domain.Quiz;
import com.technod.learning.repository.LessonProgressRepository;
import com.technod.learning.repository.LessonRepository;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import({JpaConfig.class, TimeConfig.class, InMemoryContentSource.class, LessonContentParser.class,
		LessonContentValidator.class, LessonImporter.class})
class LessonImporterTest {

	private static final String BASIC_PATH = "java/thread.md";
	private static final String MAIN_PATH = "java/synchronized.md";
	private static final String BASIC = "---\nstack: Java\ntype: BASIC\ntitle: 스레드\nsummary: 요약\n---\n기초 본문";
	private static final String QUIZ = """
			  - {question: 문제, options: [하나, 둘], answer: 2, correct: 이유, hint: 힌트, basic: thread}
			""";
	private static final String MAIN = """
			---
			stack: Java
			type: MAIN
			unit: 스레드
			order: 1
			title: 제목
			summary: 요약
			basics: [thread]
			questions: [java-01]
			quizzes:
			""" + QUIZ + QUIZ + "---\n본문";

	@Autowired
	InMemoryContentSource source;
	@Autowired
	LessonImporter importer;
	@Autowired
	LessonRepository lessonRepository;
	@Autowired
	LessonProgressRepository progressRepository;
	@Autowired
	EntityManager em;

	@BeforeEach
	void setUp() {
		Stack java = Stack.create("Java", "컬렉션, JVM", 1);
		em.persist(java);
		em.persist(Question.create(java, "java-01", "질문", Difficulty.EASY, "기준", "모범 답안"));
		source.clear();
		// 기초보다 본문이 먼저 와도 연결돼야 한다
		source.put(MAIN_PATH, MAIN).put(BASIC_PATH, BASIC);
	}

	@Test
	void 처음_반영하면_글과_연결을_모두_저장한다() {
		assertThat(run()).isEqualTo(new ImportSummary(2, 0, 0, 0));

		Lesson main = find("synchronized");
		assertThat(main.isMain()).isTrue();
		assertThat(main.getUnit()).isEqualTo("스레드");
		assertThat(main.getDisplayOrder()).isEqualTo(1);
		assertThat(main.getBody()).isEqualTo("본문");
		assertThat(main.getBasics()).extracting(Lesson::getSlug).containsExactly("thread");
		assertThat(main.getQuizzes()).hasSize(2).allMatch(quiz -> quiz.getAnswer() == 2);
		assertThat(main.getQuestions()).extracting(Question::getCode).containsExactly("java-01");
		assertThat(find("thread").isMain()).isFalse();
	}

	@Test
	void 바뀌지_않은_글은_건드리지_않는다() {
		run();
		List<Long> before = quizIds();

		assertThat(run()).isEqualTo(new ImportSummary(0, 0, 2, 0));

		assertThat(quizIds()).isEqualTo(before);
	}

	@Test
	void 고친_글은_같은_행을_바꾸고_진도는_남긴다() {
		run();
		Lesson before = find("synchronized");
		progressRepository.save(LessonProgress.complete(1L, before));
		source.put(MAIN_PATH, MAIN.replace("title: 제목", "title: 새 제목").replace("answer: 2", "answer: 1"));

		assertThat(run()).isEqualTo(new ImportSummary(0, 1, 1, 0));

		Lesson after = find("synchronized");
		assertThat(after.getId()).isEqualTo(before.getId());
		assertThat(after.getTitle()).isEqualTo("새 제목");
		assertThat(after.getQuizzes()).hasSize(2).allMatch(quiz -> quiz.getAnswer() == 1);
		assertThat(progressRepository.existsByMemberIdAndLessonId(1L, after.getId())).isTrue();
	}

	@Test
	void 파일이_없어지면_숨기고_다시_생기면_같은_행을_되살린다() {
		run();
		Long id = find("synchronized").getId();
		source.remove(MAIN_PATH);

		assertThat(run()).isEqualTo(new ImportSummary(0, 0, 1, 1));
		assertThat(find("synchronized").isActive()).isFalse();
		assertThat(run()).isEqualTo(new ImportSummary(0, 0, 1, 0));

		source.put(MAIN_PATH, MAIN);
		assertThat(run()).isEqualTo(new ImportSummary(0, 1, 1, 0));
		assertThat(find("synchronized")).returns(id, Lesson::getId).returns(true, Lesson::isActive);
	}

	@Test
	void 오류가_있으면_모두_알려_주고_아무것도_저장하지_않는다() {
		source.put("java/broken.md", "설정이 없는 파일").put(MAIN_PATH, MAIN.replace("java-01", "java-99"));

		InvalidContentException e = catchThrowableOfType(InvalidContentException.class, this::run);

		assertThat(e.errors()).hasSize(2)
				.anyMatch(error -> error.startsWith("java/broken.md: "))
				.anyMatch(error -> error.startsWith(MAIN_PATH + ": ") && error.contains("java-99"));
		assertThat(lessonRepository.count()).isZero();
	}

	@Test
	void 파일이_하나도_없는데_글이_있으면_숨기지_않고_실패한다() {
		run();
		source.clear();

		assertThat(catchThrowableOfType(InvalidContentException.class, this::run)).isNotNull();

		assertThat(find("synchronized").isActive()).isTrue();
	}

	@Test
	void 파일도_글도_없으면_그냥_끝난다() {
		source.clear();

		assertThat(run()).isEqualTo(new ImportSummary(0, 0, 0, 0));
	}

	private ImportSummary run() {
		ImportSummary summary = importer.importAll();
		em.flush();
		em.clear();
		return summary;
	}

	private Lesson find(String slug) {
		return lessonRepository.findBySlug(slug).orElseThrow();
	}

	private List<Long> quizIds() {
		return find("synchronized").getQuizzes().stream().map(Quiz::getId).toList();
	}

}
