package com.technod.learning.repository;

import java.util.List;
import java.util.Set;

import com.technod.learning.domain.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

	boolean existsByMemberIdAndLessonId(Long memberId, Long lessonId);

	@Query("""
			select p.lesson.id from LessonProgress p
			where p.memberId = :memberId and p.lesson.stack.id = :stackId""")
	Set<Long> findCompletedLessonIds(@Param("memberId") Long memberId, @Param("stackId") Long stackId);

	/** 지금 목차에 있는 본문만 센다. 숨긴 글까지 세면 완료 수가 전체 본문 수를 넘을 수 있다. */
	@Query("""
			select new com.technod.learning.repository.StackLessonCount(l.stack.id, count(p))
			from LessonProgress p
			join p.lesson l
			where p.memberId = :memberId and l.type = MAIN and l.active = true
			group by l.stack.id
			order by l.stack.id""")
	List<StackLessonCount> countCompletedByStack(@Param("memberId") Long memberId);

	/** 탈퇴한 회원의 진도를 모두 지운다. */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from LessonProgress p where p.memberId = :memberId")
	int deleteAllByMemberId(@Param("memberId") Long memberId);

}
