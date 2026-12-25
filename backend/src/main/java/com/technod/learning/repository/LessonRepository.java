package com.technod.learning.repository;

import java.util.List;
import java.util.Optional;

import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

	/** 숨긴 글까지 찾는다. 콘텐츠를 반영할 때 쓴다. */
	Optional<Lesson> findBySlug(String slug);

	Optional<Lesson> findBySlugAndTypeAndActiveTrue(String slug, LessonType type);

	/** 확인 문제와 추천 기초를 함께 가져온다. 답 채점은 트랜잭션 밖에서 하기 때문이다. */
	@EntityGraph(attributePaths = {"quizzes", "quizzes.basic"})
	Optional<Lesson> findWithQuizzesBySlugAndTypeAndActiveTrue(String slug, LessonType type);

	List<Lesson> findAllByStackIdAndTypeAndActiveTrueOrderByDisplayOrder(Long stackId, LessonType type);

	Optional<Lesson> findFirstByStackIdAndTypeAndActiveTrueAndDisplayOrderGreaterThanOrderByDisplayOrder(
			Long stackId, LessonType type, int displayOrder);

	List<Lesson> findAllByActiveTrue();

	@Query("""
			select new com.technod.learning.repository.StackLessonCount(l.stack.id, count(l))
			from Lesson l
			where l.type = MAIN and l.active = true
			group by l.stack.id
			order by l.stack.id""")
	List<StackLessonCount> countMainByStack();

}
