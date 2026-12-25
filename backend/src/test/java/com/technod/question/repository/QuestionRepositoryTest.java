package com.technod.question.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import com.technod.global.config.JpaConfig;
import com.technod.global.config.TimeConfig;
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
class QuestionRepositoryTest {

	@Autowired
	StackRepository stackRepository;
	@Autowired
	QuestionRepository questionRepository;
	@Autowired
	EntityManager em;

	int sequence;
	Stack java;
	Stack db;
	Stack oop;

	@BeforeEach
	void setUp() {
		// 화면 순서(displayOrder)를 저장 순서와 다르게 넣는다
		db = stackRepository.save(Stack.create("DB", "인덱스, 트랜잭션", 2));
		java = stackRepository.save(Stack.create("Java", "컬렉션, JVM", 1));
		oop = stackRepository.save(Stack.create("OOP", "SOLID", 3));
		save(java, true);
		save(java, true);
		save(java, false);
		save(db, true);
	}

	@Test
	void 스택은_화면_순서대로_출제_중인_질문_수와_함께() {
		assertThat(stackRepository.findAllWithActiveQuestionCount())
				.extracting(StackQuestionCount::name, StackQuestionCount::questionCount)
				.containsExactly(
						org.assertj.core.groups.Tuple.tuple("Java", 2L),
						org.assertj.core.groups.Tuple.tuple("DB", 1L),
						org.assertj.core.groups.Tuple.tuple("OOP", 0L));
	}

	@Test
	void 스택의_출제_중인_질문만_찾는다() {
		assertThat(questionRepository.findAllByStackIdAndActiveTrue(java.getId()))
				.hasSize(2)
				.allMatch(Question::isActive);
		assertThat(questionRepository.findAllByStackIdAndActiveTrue(oop.getId())).isEmpty();
	}

	@Test
	void 숨긴_질문은_ID로도_찾지_않는다() {
		Question hidden = save(db, false);
		Question shown = save(db, true);

		assertThat(questionRepository.findByIdAndActiveTrue(hidden.getId())).isEmpty();
		assertThat(questionRepository.findByIdAndActiveTrue(shown.getId())).isPresent();
	}

	@Test
	void 채점할_질문은_스택까지_함께_찾고_숨긴_질문은_찾지_않는다() {
		Question shown = save(java, true);
		Question hidden = save(java, false);
		em.flush();
		em.clear();

		Question found = questionRepository.findWithStackByIdAndActiveTrue(shown.getId()).orElseThrow();
		em.clear();

		// 영속성 컨텍스트 밖(트랜잭션 없는 채점 구간)에서도 스택 이름을 읽을 수 있어야 한다
		assertThat(found.getStack().getName()).isEqualTo("Java");
		assertThat(questionRepository.findWithStackByIdAndActiveTrue(hidden.getId())).isEmpty();
	}

	@Test
	void 질문_코드는_겹칠_수_없다() {
		questionRepository.saveAndFlush(Question.create(java, "java-01", "질문", Difficulty.EASY, "기준", "모범 답안"));

		assertThatThrownBy(() -> questionRepository.saveAndFlush(
				Question.create(java, "java-01", "다른 질문", Difficulty.EASY, "기준", "모범 답안")))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void 코드로_찾을_때는_숨긴_질문도_찾는다() {
		Question shown = save(java, true);
		Question hidden = save(java, false);

		assertThat(questionRepository.findAllByCodeIn(List.of(shown.getCode(), hidden.getCode(), "none")))
				.containsExactlyInAnyOrder(shown, hidden);
	}

	@Test
	void 생성_수정_시각이_채워진다() {
		Question question = save(java, true);

		assertThat(question.getCreatedAt()).isNotNull();
		assertThat(question.getUpdatedAt()).isNotNull();
	}

	private Question save(Stack stack, boolean active) {
		Question question = Question.create(stack, "code-" + ++sequence, "질문", Difficulty.MEDIUM, "기준", "모범 답안");
		if (!active) {
			question.deactivate();
		}
		return questionRepository.save(question);
	}

}
