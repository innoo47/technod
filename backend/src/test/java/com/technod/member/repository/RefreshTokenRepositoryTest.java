package com.technod.member.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import com.technod.global.config.JpaConfig;
import com.technod.global.config.TimeConfig;
import com.technod.member.domain.Member;
import com.technod.member.domain.RefreshToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@DataJpaTest
@Import({JpaConfig.class, TimeConfig.class})
class RefreshTokenRepositoryTest {

	static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 13, 14, 0);

	@Autowired
	MemberRepository memberRepository;
	@Autowired
	RefreshTokenRepository refreshTokenRepository;

	Member alice;
	Member bob;

	@BeforeEach
	void setUp() {
		var encoder = new BCryptPasswordEncoder(4);
		alice = memberRepository.save(Member.create("alice@example.com", "password1234", "앨리스", encoder));
		bob = memberRepository.save(Member.create("bob@example.com", "password1234", "밥이에요", encoder));
	}

	@Test
	void 해시로_찾고_생성_시각이_채워진다() {
		refreshTokenRepository.save(RefreshToken.issue(alice, "alice-token", NOW.plusDays(14)));

		RefreshToken found = refreshTokenRepository.findByTokenHash(RefreshToken.hash("alice-token")).orElseThrow();

		assertThat(found.memberId()).isEqualTo(alice.getId());
		assertThat(found.getCreatedAt()).isNotNull();
	}

	@Test
	void 회원의_토큰만_모두_지운다() {
		refreshTokenRepository.save(RefreshToken.issue(alice, "alice-1", NOW.plusDays(14)));
		refreshTokenRepository.save(RefreshToken.issue(alice, "alice-2", NOW.plusDays(14)));
		refreshTokenRepository.save(RefreshToken.issue(bob, "bob-1", NOW.plusDays(14)));

		int deleted = refreshTokenRepository.deleteAllByMemberId(alice.getId());

		assertThat(deleted).isEqualTo(2);
		assertThat(refreshTokenRepository.findAll()).extracting(RefreshToken::memberId).containsOnly(bob.getId());
	}

	@Test
	void 해시로_하나만_지운다() {
		refreshTokenRepository.save(RefreshToken.issue(alice, "alice-1", NOW.plusDays(14)));
		refreshTokenRepository.save(RefreshToken.issue(alice, "alice-2", NOW.plusDays(14)));

		assertThat(refreshTokenRepository.deleteByTokenHash(RefreshToken.hash("alice-1"))).isEqualTo(1);
		assertThat(refreshTokenRepository.count()).isEqualTo(1);
	}

	@Test
	void 만료된_토큰만_지운다() {
		refreshTokenRepository.save(RefreshToken.issue(alice, "expired", NOW.minusSeconds(1)));
		refreshTokenRepository.save(RefreshToken.issue(alice, "just-expired", NOW));
		refreshTokenRepository.save(RefreshToken.issue(alice, "valid", NOW.plusSeconds(1)));

		assertThat(refreshTokenRepository.deleteAllExpired(NOW)).isEqualTo(2);
		assertThat(refreshTokenRepository.findAll()).extracting(RefreshToken::getTokenHash)
				.containsOnly(RefreshToken.hash("valid"));
	}

}
