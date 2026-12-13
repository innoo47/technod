package com.technod.member.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class RefreshTokenTest {

	private final Member member = Member.create("dev@example.com", "password1234", "닉네임", new BCryptPasswordEncoder(4));

	@Test
	void 원문이_아니라_SHA256_해시를_저장한다() {
		RefreshToken token = RefreshToken.issue(member, "raw-token", LocalDateTime.of(2026, 12, 27, 0, 0));

		assertThat(token.getTokenHash())
				.hasSize(64)
				.isNotEqualTo("raw-token")
				.isEqualTo(RefreshToken.hash("raw-token"));
	}

	@Test
	void 같은_원문은_같은_해시_다른_원문은_다른_해시() {
		assertThat(RefreshToken.hash("a")).isEqualTo(RefreshToken.hash("a"));
		assertThat(RefreshToken.hash("a")).isNotEqualTo(RefreshToken.hash("b"));
	}

	@Test
	void 만료_시각이_되면_만료로_본다() {
		LocalDateTime expiresAt = LocalDateTime.of(2026, 12, 27, 0, 0);
		RefreshToken token = RefreshToken.issue(member, "raw-token", expiresAt);

		assertThat(token.isExpired(expiresAt.minusSeconds(1))).isFalse();
		assertThat(token.isExpired(expiresAt)).isTrue();
		assertThat(token.isExpired(expiresAt.plusDays(1))).isTrue();
	}

}
