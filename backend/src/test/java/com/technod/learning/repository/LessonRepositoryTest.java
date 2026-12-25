package com.technod.learning.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import com.technod.global.config.JpaConfig;
import com.technod.global.config.TimeConfig;
import com.technod.learning.LearningFixtures;
import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonProgress;
import com.technod.learning.domain.LessonRelations;
import com.technod.learning.domain.LessonType;
import com.technod.learning.domain.Quiz;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
@Import({JpaConfig.class, TimeConfig.class})
class LessonRepositoryTest {

	private static final Long ME = 1L;
	private static final Long OTHER = 2L;

	@Autowired
	LessonRepository lessonRepository;
	@Autowired
	LessonProgressRepository progressRepository;
	@Autowired
	EntityManager em;

	Stack java;
	Stack db;

	@BeforeEach
	void setUp() {
		java = persist(Stack.create("Java", "컬렉션, JVM", 1));
		db = persist(Stack.create("DB", "인덱스", 2));
	}

	@Test
	void 연결된_글과_문제를_넣은_순서대로_읽는다() {
		Lesson heap = save(LearningFixtures.basic(java, "heap"));
		Lesson thread = save(LearningFixtures.basic(java, "thread"));
		Question second = persist(Question.create(java, "java-02", "질문 2", Difficulty.EASY, "기준", "모범 답안"));
		Question first = persist(Question.create(java, "java-01", "질문 1", Difficulty.EASY, "기준", "모범 답안"));
		Lesson lesson = save(LearningFixtures.main(java, "synchronized", 1));
		lesson.replaceRelations(new LessonRelations(List.of(thread, heap),
				List.of(LearningFixtures.quiz(3, thread), LearningFixtures.quiz(1, heap)), List.of(second, first)));
		flushAndClear();

		Lesson found = lessonRepository.findBySlug("synchronized").orElseThrow();

		assertThat(found.getBasics()).extracting(Lesson::getSlug).containsExactly("thread", "heap");
		assertThat(found.getQuizzes()).extracting(Quiz::getAnswer).containsExactly(3, 1);
		assertThat(found.getQuizzes().getFirst().getOptions()).containsExactly("하나", "둘", "셋");
		assertThat(found.getQuestions()).extracting(Question::getCode).containsExactly("java-02", "java-01");
	}

	@Test
	void 연결을_바꾸면_옛_문제는_지워진다() {
		Lesson basic = save(LearningFixtures.basic(java, "thread"));
		Lesson lesson = save(LearningFixtures.main(java, "synchronized", 1));
		lesson.replaceRelations(new LessonRelations(List.of(basic), List.of(LearningFixtures.quiz(1, basic),
				LearningFixtures.quiz(2, basic), LearningFixtures.quiz(3, basic)), List.of()));
		flushAndClear();

		Lesson found = lessonRepository.findBySlug("synchronized").orElseThrow();
		Lesson foundBasic = lessonRepository.findBySlug("thread").orElseThrow();
		found.replaceRelations(new LessonRelations(List.of(foundBasic),
				List.of(LearningFixtures.quiz(2, foundBasic), LearningFixtures.quiz(1, foundBasic)), List.of()));
		flushAndClear();

		assertThat(em.createQuery("select q.answer from Quiz q order by q.position", Integer.class).getResultList())
				.containsExactly(2, 1);
	}

	@Test
	void 확인_문제까지_한_번에_가져온다() {
		Lesson basic = save(LearningFixtures.basic(java, "thread"));
		Lesson lesson = save(LearningFixtures.main(java, "synchronized", 1));
		lesson.replaceRelations(new LessonRelations(List.of(basic),
				List.of(LearningFixtures.quiz(1, basic), LearningFixtures.quiz(2, basic)), List.of()));
		flushAndClear();

		Lesson found = lessonRepository.findWithQuizzesBySlugAndTypeAndActiveTrue("synchronized", LessonType.MAIN)
				.orElseThrow();
		em.clear();

		// 영속성 컨텍스트 밖(트랜잭션 없는 제출 처리)에서도 읽혀야 한다
		assertThat(found.getQuizzes()).extracting(quiz -> quiz.getBasic().getSlug()).containsExactly("thread", "thread");
	}

	@Test
	void 기초와_숨긴_글은_본문으로_찾지_않는다() {
		save(LearningFixtures.basic(java, "thread"));
		hide(save(LearningFixtures.main(java, "hidden", 1)));

		assertThat(lessonRepository.findBySlugAndTypeAndActiveTrue("thread", LessonType.MAIN)).isEmpty();
		assertThat(lessonRepository.findBySlugAndTypeAndActiveTrue("hidden", LessonType.MAIN)).isEmpty();
	}

	@Test
	void 스택의_본문을_순서대로_찾는다() {
		save(LearningFixtures.main(java, "second", 2));
		save(LearningFixtures.main(java, "first", 1));
		save(LearningFixtures.basic(java, "thread"));
		save(LearningFixtures.main(db, "index", 1));

		assertThat(lessonRepository.findAllByStackIdAndTypeAndActiveTrueOrderByDisplayOrder(java.getId(),
				LessonType.MAIN)).extracting(Lesson::getSlug).containsExactly("first", "second");
	}

	@Test
	void 다음_본문은_숨긴_글과_다른_스택을_건너뛴다() {
		save(LearningFixtures.main(java, "first", 1));
		hide(save(LearningFixtures.main(java, "second", 2)));
		save(LearningFixtures.main(java, "third", 3));
		save(LearningFixtures.main(db, "index", 2));

		assertThat(next(1)).isEqualTo("third");
		assertThat(next(3)).isNull();
	}

	@Test
	void 스택별_본문_수는_기초와_숨긴_글을_빼고_센다() {
		save(LearningFixtures.main(java, "first", 1));
		save(LearningFixtures.main(java, "second", 2));
		hide(save(LearningFixtures.main(java, "hidden", 3)));
		save(LearningFixtures.basic(db, "table"));

		assertThat(lessonRepository.countMainByStack()).containsExactly(new StackLessonCount(java.getId(), 2));
	}

	@Test
	void 완료한_본문_수는_내_것만_숨긴_글과_기초가_된_글을_빼고_센다() {
		Lesson first = save(LearningFixtures.main(java, "first", 1));
		Lesson hidden = hide(save(LearningFixtures.main(java, "hidden", 2)));
		Lesson demoted = save(LearningFixtures.main(java, "demoted", 3));
		Lesson index = save(LearningFixtures.main(db, "index", 1));
		List.of(first, hidden, demoted).forEach(lesson -> complete(ME, lesson));
		complete(OTHER, index);
		demoted.updateAsBasic(java, "제목", "요약", "본문", LearningFixtures.HASH);

		assertThat(progressRepository.countCompletedByStack(ME))
				.containsExactly(new StackLessonCount(java.getId(), 1));
		assertThat(progressRepository.findCompletedLessonIds(ME, db.getId())).isEmpty();
		assertThat(progressRepository.findCompletedLessonIds(OTHER, db.getId())).containsExactly(index.getId());
	}

	@Test
	void 같은_본문을_두_번_완료로_저장할_수_없다() {
		Lesson lesson = save(LearningFixtures.main(java, "first", 1));
		complete(ME, lesson);

		assertThat(progressRepository.existsByMemberIdAndLessonId(ME, lesson.getId())).isTrue();
		assertThatThrownBy(() -> complete(ME, lesson)).isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void 한_회원의_진도만_모두_지운다() {
		Lesson lesson = save(LearningFixtures.main(java, "first", 1));
		complete(ME, lesson);
		complete(OTHER, lesson);

		assertThat(progressRepository.deleteAllByMemberId(ME)).isEqualTo(1);

		assertThat(progressRepository.findAll()).extracting(LessonProgress::getMemberId).containsExactly(OTHER);
	}

	private String next(int order) {
		return lessonRepository
				.findFirstByStackIdAndTypeAndActiveTrueAndDisplayOrderGreaterThanOrderByDisplayOrder(java.getId(),
						LessonType.MAIN, order)
				.map(Lesson::getSlug).orElse(null);
	}

	private void complete(Long memberId, Lesson lesson) {
		progressRepository.saveAndFlush(LessonProgress.complete(memberId, lesson));
	}

	private Lesson hide(Lesson lesson) {
		lesson.deactivate();
		return lesson;
	}

	private Lesson save(Lesson lesson) {
		return lessonRepository.save(lesson);
	}

	private <T> T persist(T entity) {
		em.persist(entity);
		return entity;
	}

	private void flushAndClear() {
		em.flush();
		em.clear();
	}

}
