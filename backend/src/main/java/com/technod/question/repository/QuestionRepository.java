package com.technod.question.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.technod.question.domain.Question;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {

	/** 스택의 출제 중인 질문. 인덱스 {@code idx_question_stack_active}를 쓴다. */
	List<Question> findAllByStackIdAndActiveTrue(Long stackId);

	Optional<Question> findByIdAndActiveTrue(Long id);

	/** 채점할 질문. 채점은 트랜잭션 밖에서 하므로 스택까지 미리 가져온다. */
	@EntityGraph(attributePaths = "stack")
	Optional<Question> findWithStackByIdAndActiveTrue(Long id);

	/** 학습 콘텐츠가 가리키는 질문. 숨긴 질문도 찾는다. */
	List<Question> findAllByCodeIn(Collection<String> codes);

}
