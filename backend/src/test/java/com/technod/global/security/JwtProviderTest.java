package com.technod.global.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import org.junit.jupiter.api.Test;

class JwtProviderTest {

	static final String SECRET = "test-only-jwt-secret-0123456789-0123456789";
	static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
	static final Instant NOW = Instant.parse("2026-12-13T05:00:00Z");

	static JwtProvider providerAt(Instant now) {
		JwtProperties properties = new JwtProperties(SECRET, Duration.ofHours(1), Duration.ofDays(14), "-");
		return new JwtProvider(properties, Clock.fixed(now, SEOUL));
	}

	private final JwtProvider provider = providerAt(NOW);

	@Test
	void access_token에서_회원_ID를_꺼낸다() {
		AccessToken token = provider.createAccessToken(7L);

		assertThat(provider.parseAccessToken(token.value())).isEqualTo(7L);
		assertThat(token.expiresIn()).isEqualTo(3600);
	}

	@Test
	void 만료된_access_token은_TOKEN_EXPIRED() {
		String token = providerAt(NOW.minus(Duration.ofHours(2))).createAccessToken(7L).value();

		assertThatThrownBy(() -> provider.parseAccessToken(token))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(ErrorCode.TOKEN_EXPIRED);
	}

	@Test
	void 위조된_access_token은_UNAUTHORIZED() {
		String token = provider.createAccessToken(7L).value();
		String tampered = token.substring(0, token.length() - 2) + (token.endsWith("AA") ? "BB" : "AA");

		assertThatThrownBy(() -> provider.parseAccessToken(tampered))
				.extracting("errorCode").isEqualTo(ErrorCode.UNAUTHORIZED);
		assertThatThrownBy(() -> provider.parseAccessToken("not-a-jwt"))
				.extracting("errorCode").isEqualTo(ErrorCode.UNAUTHORIZED);
	}

	@Test
	void refresh_token을_access_token으로_쓸_수_없고_그_반대도_안된다() {
		String refresh = provider.createRefreshToken(7L);
		String access = provider.createAccessToken(7L).value();

		assertThatThrownBy(() -> provider.parseAccessToken(refresh))
				.extracting("errorCode").isEqualTo(ErrorCode.UNAUTHORIZED);
		assertThatThrownBy(() -> provider.parseRefreshToken(access))
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);
	}

	@Test
	void refresh_token은_매번_다르고_회원_ID를_담는다() {
		String first = provider.createRefreshToken(7L);
		String second = provider.createRefreshToken(7L);

		assertThat(first).isNotEqualTo(second);
		assertThat(provider.parseRefreshToken(first)).isEqualTo(7L);
	}

	@Test
	void 만료된_refresh_token은_INVALID_REFRESH_TOKEN() {
		String token = providerAt(NOW.minus(Duration.ofDays(15))).createRefreshToken(7L);

		assertThatThrownBy(() -> provider.parseRefreshToken(token))
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);
	}

	@Test
	void refresh_token_만료_시각은_지금부터_14일_뒤() {
		assertThat(provider.refreshTokenExpiresAt()).isEqualTo(NOW.plus(Duration.ofDays(14)));
	}

}
