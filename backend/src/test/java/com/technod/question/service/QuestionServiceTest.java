package com.technod.question.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

import com.technod.global.error.ErrorCode;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import com.technod.question.dto.QuestionResponse;
import com.technod.question.dto.StackResponse;
import com.technod.question.repository.QuestionRepository;
import com.technod.question.repository.StackQuestionCount;
import com.technod.question.repository.StackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

	@Mock
	StackRepository stackRepository;
	@Mock
	QuestionRepository questionRepository;

	QuestionService service;
	final Stack java = Stack.create("Java", "컬렉션, JVM", 1);

	@BeforeEach
	void setUp() {
		service = new QuestionService(stackRepository, questionRepository);
	}

	@Test
	void 스택_목록을_돌려준다() {
		given(stackRepository.findAllWithActiveQuestionCount())
				.willReturn(List.of(new StackQuestionCount(1L, "Java", "컬렉션, JVM", 20)));

		assertThat(service.findStacks()).containsExactly(new StackResponse(1L, "Java", "컬렉션, JVM", 20));
	}

	@Test
	void 출제_질문은_모두_담되_순서를_섞는다() {
		List<Question> questions = LongStream.rangeClosed(1, 20).mapToObj(this::question).toList();
		given(stackRepository.existsById(1L)).willReturn(true);
		given(questionRepository.findAllByStackIdAndActiveTrue(1L)).willReturn(questions);

		List<Long> first = service.findQuestionsToSolve(1L).stream().map(QuestionResponse::id).toList();
		List<Long> second = service.findQuestionsToSolve(1L).stream().map(QuestionResponse::id).toList();

		assertThat(first).containsExactlyInAnyOrderElementsOf(LongStream.rangeClosed(1, 20).boxed().toList());
		// 20개를 두 번 섞어 둘 다 원래 순서일 확률은 사실상 0이다
		assertThat(first.equals(LongStream.rangeClosed(1, 20).boxed().toList())
				&& second.equals(first)).isFalse();
	}

	@Test
	void 없는_스택이면_STACK_NOT_FOUND() {
		given(stackRepository.existsById(99L)).willReturn(false);

		assertThatThrownBy(() -> service.findQuestionsToSolve(99L))
				.extracting("errorCode").isEqualTo(ErrorCode.STACK_NOT_FOUND);
	}

	@Test
	void 질문_하나를_돌려준다() {
		given(questionRepository.findByIdAndActiveTrue(7L)).willReturn(Optional.of(question(7L)));

		assertThat(service.findQuestion(7L)).isEqualTo(new QuestionResponse(7L, "질문 7", Difficulty.MEDIUM));
	}

	@Test
	void 없거나_숨긴_질문이면_QUESTION_NOT_FOUND() {
		given(questionRepository.findByIdAndActiveTrue(7L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.findQuestion(7L))
				.extracting("errorCode").isEqualTo(ErrorCode.QUESTION_NOT_FOUND);
	}

	private Question question(long id) {
		Question question = Question.create(java, "java-" + id, "질문 " + id, Difficulty.MEDIUM, "기준", "모범 답안");
		ReflectionTestUtils.setField(question, "id", id);
		return question;
	}

}
