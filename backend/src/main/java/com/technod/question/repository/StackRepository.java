package com.technod.question.repository;

import java.util.List;

import com.technod.question.domain.Stack;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StackRepository extends JpaRepository<Stack, Long> {

	/** 모든 스택을 화면 순서대로, 출제 중인({@code active=true}) 질문 수와 함께 조회한다. */
	@Query("""
			select new com.technod.question.repository.StackQuestionCount(s.id, s.name, s.description, count(q.id))
			from Stack s
			left join Question q on q.stack = s and q.active = true
			group by s.id, s.name, s.description, s.displayOrder
			order by s.displayOrder""")
	List<StackQuestionCount> findAllWithActiveQuestionCount();

}
