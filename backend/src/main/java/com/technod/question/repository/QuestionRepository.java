package com.technod.question.repository;

import java.util.List;
import java.util.Optional;

import com.technod.question.domain.Question;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {

	/** 스택의 출제 중인 질문. 인덱스 {@code idx_question_stack_active}를 쓴다. */
	List<Question> findAllByStackIdAndActiveTrue(Long stackId);

	Optional<Question> findByIdAndActiveTrue(Long id);

}
