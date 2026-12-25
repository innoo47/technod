package com.technod.attempt.repository;

import java.util.Optional;

import com.technod.attempt.domain.Attempt;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 풀이 저장과 조회. 통계 집계는 여기에 두지 않는다(ISP, {@code StatsQueryRepository}). */
public interface AttemptRepository extends JpaRepository<Attempt, Long> {

	/** 회원의 풀이를 최신순으로 조회한다. {@code stackId}가 null이면 모든 스택을 본다. */
	@Query("""
			select new com.technod.attempt.repository.AttemptSummary(
				a.id, s.name, q.content, a.score.value, a.createdAt)
			from Attempt a
			join a.question q
			join q.stack s
			where a.memberId = :memberId and (:stackId is null or s.id = :stackId)
			order by a.createdAt desc, a.id desc""")
	Slice<AttemptSummary> findSummaries(@Param("memberId") Long memberId, @Param("stackId") Long stackId,
			Pageable pageable);

	/** 회원 본인의 풀이만 찾는다. 상세 화면에 필요한 질문과 스택을 함께 가져온다. */
	@EntityGraph(attributePaths = "question.stack")
	Optional<Attempt> findByIdAndMemberId(Long id, Long memberId);

	/** 탈퇴한 회원의 풀이를 모두 지운다. */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from Attempt a where a.memberId = :memberId")
	int deleteAllByMemberId(@Param("memberId") Long memberId);

}
