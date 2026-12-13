package com.technod.member.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import com.technod.member.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByTokenHash(String tokenHash);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from RefreshToken r where r.tokenHash = :tokenHash")
	int deleteByTokenHash(@Param("tokenHash") String tokenHash);

	/** 그 회원의 모든 기기에서 로그아웃시킨다(토큰 재사용 감지, 탈퇴). */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from RefreshToken r where r.member.id = :memberId")
	int deleteAllByMemberId(@Param("memberId") Long memberId);

	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("delete from RefreshToken r where r.expiresAt <= :now")
	int deleteAllExpired(@Param("now") LocalDateTime now);

}
