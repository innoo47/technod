package com.technod.learning.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.List;
import java.util.Optional;

import com.technod.global.error.ErrorCode;
import com.technod.learning.LearningFixtures;
import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonProgress;
import com.technod.learning.domain.LessonRelations;
import com.technod.learning.domain.LessonType;
import com.technod.learning.dto.QuizSubmissionRequest;
import com.technod.learning.dto.QuizSubmissionResponse;
import com.technod.learning.repository.LessonProgressRepository;
import com.technod.learning.repository.LessonRepository;
import com.technod.question.domain.Stack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

	private static final Long ME = 1L;
	private static final Long LESSON_ID = 5L;
	private static final QuizSubmissionRequest ALL_CORRECT = new QuizSubmissionRequest(List.of(2, 3));
	private static final QuizSubmissionRequest ONE_WRONG = new QuizSubmissionRequest(List.of(2, 1));

	@Mock
	LessonRepository lessonRepository;
	@Mock
	LessonProgressRepository progressRepository;

	QuizService service;

	@BeforeEach
	void setUp() {
		service = new QuizService(lessonRepository, progressRepository);
	}

	@Test
	void 모두_맞히면_완료로_저장하고_설명을_보여_준다() {
		givenLesson();

		assertThat(service.submit(ME, "synchronized", ALL_CORRECT)).isEqualTo(new QuizSubmissionResponse(List.of(
				new QuizSubmissionResponse.Result(true, "맞은 이유", null, null),
				new QuizSubmissionResponse.Result(true, "맞은 이유", null, null)), true));
		verify(progressRepository).save(any(LessonProgress.class));
	}

	@Test
	void 틀린_문제에는_힌트와_추천_기초만_알려_주고_저장하지_않는다() {
		givenLesson();

		assertThat(service.submit(ME, "synchronized", ONE_WRONG)).isEqualTo(new QuizSubmissionResponse(List.of(
				new QuizSubmissionResponse.Result(true, "맞은 이유", null, null),
				new QuizSubmissionResponse.Result(false, null, "힌트", "thread")), false));
		verify(progressRepository, never()).save(any());
	}

	@Test
	void 완료한_뒤에는_틀려도_완료_상태다() {
		givenLesson();
		given(progressRepository.existsByMemberIdAndLessonId(ME, LESSON_ID)).willReturn(true);

		assertThat(service.submit(ME, "synchronized", ONE_WRONG).completed()).isTrue();
	}

	@Test
	void 이미_완료했으면_다시_저장하지_않는다() {
		givenLesson();
		given(progressRepository.existsByMemberIdAndLessonId(ME, LESSON_ID)).willReturn(true);

		assertThat(service.submit(ME, "synchronized", ALL_CORRECT).completed()).isTrue();
		verify(progressRepository, never()).save(any());
	}

	@Test
	void 같은_제출이_먼저_저장됐으면_완료로_본다() {
		givenLesson();
		given(progressRepository.existsByMemberIdAndLessonId(ME, LESSON_ID)).willReturn(false, true);
		given(progressRepository.save(any())).willThrow(new DataIntegrityViolationException("uk"));

		assertThat(service.submit(ME, "synchronized", ALL_CORRECT).completed()).isTrue();
	}

	@Test
	void 다른_이유로_저장하지_못했으면_숨기지_않는다() {
		givenLesson();
		given(progressRepository.save(any())).willThrow(new DataIntegrityViolationException("fk"));

		assertThatThrownBy(() -> service.submit(ME, "synchronized", ALL_CORRECT))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void 없는_본문이면_LESSON_NOT_FOUND() {
		given(lessonRepository.findWithQuizzesBySlugAndTypeAndActiveTrue("none", LessonType.MAIN))
				.willReturn(Optional.empty());

		assertThatThrownBy(() -> service.submit(ME, "none", ALL_CORRECT))
				.extracting("errorCode").isEqualTo(ErrorCode.LESSON_NOT_FOUND);
	}

	/** 정답이 2번, 3번인 본문. */
	private void givenLesson() {
		Stack java = Stack.create("Java", "컬렉션, JVM", 1);
		Lesson basic = LearningFixtures.basic(java, "thread");
		Lesson lesson = LearningFixtures.main(java, "synchronized", 1);
		ReflectionTestUtils.setField(lesson, "id", LESSON_ID);
		lesson.replaceRelations(new LessonRelations(List.of(basic),
				List.of(LearningFixtures.quiz(2, basic), LearningFixtures.quiz(3, basic)), List.of()));
		given(lessonRepository.findWithQuizzesBySlugAndTypeAndActiveTrue("synchronized", LessonType.MAIN))
				.willReturn(Optional.of(lesson));
	}

}
