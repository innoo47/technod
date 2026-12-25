package com.technod.learning.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import com.technod.global.error.ErrorCode;
import com.technod.learning.LearningFixtures;
import com.technod.question.domain.Stack;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LessonTest {

	private final Stack java = Stack.create("Java", "컬렉션, JVM", 1);
	private Lesson lesson;

	@BeforeEach
	void setUp() {
		Lesson basic = LearningFixtures.basic(java, "thread");
		lesson = LearningFixtures.main(java, "synchronized", 1);
		lesson.replaceRelations(new LessonRelations(List.of(basic),
				List.of(LearningFixtures.quiz(2, basic), LearningFixtures.quiz(3, basic)), List.of()));
	}

	@Test
	void 문제마다_맞았는지_알려_준다() {
		assertThat(lesson.grade(List.of(2, 1))).extracting(QuizResult::correct).containsExactly(true, false);
	}

	@Test
	void 답의_개수가_문제_수와_다르면_INVALID_INPUT() {
		for (List<Integer> answers : List.of(List.of(2), List.of(2, 3, 1))) {
			assertThatThrownBy(() -> lesson.grade(answers))
					.extracting("errorCode").isEqualTo(ErrorCode.INVALID_INPUT);
		}
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 4})
	void 보기에_없는_번호면_INVALID_INPUT(int choice) {
		assertThatThrownBy(() -> lesson.grade(List.of(2, choice)))
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_INPUT);
	}

	@Test
	void 해시가_같으면_최신이다() {
		assertThat(lesson.isUpToDate(LearningFixtures.HASH)).isTrue();
		assertThat(lesson.isUpToDate("b".repeat(64))).isFalse();
	}

	@Test
	void 숨긴_글은_해시가_같아도_다시_반영해야_한다() {
		lesson.deactivate();

		assertThat(lesson.isUpToDate(LearningFixtures.HASH)).isFalse();
	}

	@Test
	void 기초로_바꾸면_단원과_순서가_없어지고_다시_보인다() {
		lesson.deactivate();

		lesson.updateAsBasic(java, "제목", "요약", "본문", LearningFixtures.HASH);

		assertThat(lesson.isMain()).isFalse();
		assertThat(lesson.getUnit()).isNull();
		assertThat(lesson.getDisplayOrder()).isNull();
		assertThat(lesson.isActive()).isTrue();
	}

}
