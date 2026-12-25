package com.technod.learning.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.technod.global.error.ErrorCode;
import com.technod.learning.LearningFixtures;
import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonRelations;
import com.technod.learning.domain.LessonType;
import com.technod.learning.dto.CurriculumResponse;
import com.technod.learning.dto.LessonResponse;
import com.technod.learning.dto.StackLessonCountResponse;
import com.technod.learning.dto.StackProgressResponse;
import com.technod.learning.repository.LessonProgressRepository;
import com.technod.learning.repository.LessonRepository;
import com.technod.learning.repository.StackLessonCount;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import com.technod.question.repository.StackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

	private static final Long ME = 1L;
	private static final Long JAVA = 10L;

	@Mock
	StackRepository stackRepository;
	@Mock
	LessonRepository lessonRepository;
	@Mock
	LessonProgressRepository progressRepository;

	final Stack java = withId(Stack.create("Java", "컬렉션, JVM", 1), JAVA);
	LessonService service;

	@BeforeEach
	void setUp() {
		service = new LessonService(stackRepository, lessonRepository, progressRepository);
	}

	@Test
	void 스택별_본문_수와_완료한_수를_돌려준다() {
		given(lessonRepository.countMainByStack()).willReturn(List.of(new StackLessonCount(JAVA, 15)));
		given(progressRepository.countCompletedByStack(ME)).willReturn(List.of(new StackLessonCount(JAVA, 13)));

		assertThat(service.countLessons()).containsExactly(new StackLessonCountResponse(JAVA, 15));
		assertThat(service.countCompleted(ME)).containsExactly(new StackProgressResponse(JAVA, 13));
	}

	@Test
	void 목차는_단원으로_묶고_순서상_첫_미완료_본문을_다음_차례로_알려_준다() {
		givenCurriculum(Set.of(1L, 3L), main(1, "메모리"), main(2, "메모리"), main(3, "스레드"));

		CurriculumResponse curriculum = service.findCurriculum(ME, JAVA);

		assertThat(curriculum.stackName()).isEqualTo("Java");
		assertThat(curriculum.nextSlug()).isEqualTo("lesson-2");
		assertThat(curriculum.units()).extracting(CurriculumResponse.Unit::name).containsExactly("메모리", "스레드");
		assertThat(curriculum.units()).flatExtracting(CurriculumResponse.Unit::lessons)
				.extracting(CurriculumResponse.Item::slug).containsExactly("lesson-1", "lesson-2", "lesson-3");
		assertThat(curriculum.units()).flatExtracting(CurriculumResponse.Unit::lessons)
				.extracting(CurriculumResponse.Item::completed).containsExactly(true, false, true);
	}

	@Test
	void 모두_마치면_다음_차례가_없다() {
		givenCurriculum(Set.of(1L), main(1, "메모리"));

		assertThat(service.findCurriculum(ME, JAVA).nextSlug()).isNull();
	}

	@Test
	void 본문이_없는_스택은_빈_목차다() {
		givenCurriculum(Set.of());

		assertThat(service.findCurriculum(ME, JAVA)).isEqualTo(new CurriculumResponse(JAVA, "Java", null, List.of()));
	}

	@Test
	void 없는_스택이면_STACK_NOT_FOUND() {
		given(stackRepository.findById(99L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.findCurriculum(ME, 99L))
				.extracting("errorCode").isEqualTo(ErrorCode.STACK_NOT_FOUND);
	}

	@Test
	void 본문에_기초와_문제와_관련_질문과_다음_본문을_담는다() {
		Lesson lesson = main(1, "스레드");
		Lesson basic = LearningFixtures.basic(java, "thread");
		Question shown = withId(question("java-01"), 7L);
		Question hidden = withId(question("java-02"), 8L);
		hidden.deactivate();
		lesson.replaceRelations(new LessonRelations(List.of(basic), List.of(LearningFixtures.quiz(2, basic)),
				List.of(hidden, shown)));
		given(lessonRepository.findBySlugAndTypeAndActiveTrue("lesson-1", LessonType.MAIN))
				.willReturn(Optional.of(lesson));
		given(progressRepository.existsByMemberIdAndLessonId(ME, 1L)).willReturn(true);
		given(lessonRepository.findFirstByStackIdAndTypeAndActiveTrueAndDisplayOrderGreaterThanOrderByDisplayOrder(
				JAVA, LessonType.MAIN, 1)).willReturn(Optional.of(main(2, "스레드")));

		assertThat(service.findLesson(ME, "lesson-1")).isEqualTo(new LessonResponse("lesson-1", JAVA, "Java", "스레드",
				"lesson-1 제목", "요약", "본문", true,
				List.of(new LessonResponse.Basic("thread", "thread 제목", "기초 본문")),
				List.of(new LessonResponse.QuizItem("문제", List.of("하나", "둘", "셋"))),
				List.of(new LessonResponse.RelatedQuestion(7L, "질문")),
				new LessonResponse.NextLesson("lesson-2", "lesson-2 제목")));
	}

	@Test
	void 마지막_본문은_다음_본문이_없다() {
		given(lessonRepository.findBySlugAndTypeAndActiveTrue("lesson-1", LessonType.MAIN))
				.willReturn(Optional.of(main(1, "스레드")));

		assertThat(service.findLesson(ME, "lesson-1").next()).isNull();
	}

	@Test
	void 없는_본문이면_LESSON_NOT_FOUND() {
		given(lessonRepository.findBySlugAndTypeAndActiveTrue("none", LessonType.MAIN)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.findLesson(ME, "none"))
				.extracting("errorCode").isEqualTo(ErrorCode.LESSON_NOT_FOUND);
	}

	private void givenCurriculum(Set<Long> completed, Lesson... lessons) {
		given(stackRepository.findById(JAVA)).willReturn(Optional.of(java));
		given(lessonRepository.findAllByStackIdAndTypeAndActiveTrueOrderByDisplayOrder(JAVA, LessonType.MAIN))
				.willReturn(List.of(lessons));
		given(progressRepository.findCompletedLessonIds(ME, JAVA)).willReturn(completed);
	}

	/** ID와 순서가 같은 본문. */
	private Lesson main(int order, String unit) {
		String slug = "lesson-" + order;
		return withId(Lesson.main(java, slug, unit, order, slug + " 제목", "요약", "본문", LearningFixtures.HASH),
				(long) order);
	}

	private Question question(String code) {
		return Question.create(java, code, "질문", Difficulty.EASY, "기준", "모범 답안");
	}

	private static <T> T withId(T entity, Long id) {
		ReflectionTestUtils.setField(entity, "id", id);
		return entity;
	}

}
