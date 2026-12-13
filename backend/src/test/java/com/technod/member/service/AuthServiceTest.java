package com.technod.member.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import com.technod.global.error.ErrorCode;
import com.technod.global.security.JwtProperties;
import com.technod.global.security.JwtProvider;
import com.technod.member.domain.Member;
import com.technod.member.domain.RefreshToken;
import com.technod.member.dto.LoginRequest;
import com.technod.member.repository.MemberRepository;
import com.technod.member.repository.RefreshTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

	static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
	static final Instant NOW = Instant.parse("2026-12-13T05:00:00Z");

	@Mock
	MemberRepository memberRepository;
	@Mock
	RefreshTokenRepository refreshTokenRepository;

	final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
	final Clock clock = Clock.fixed(NOW, SEOUL);
	final JwtProvider jwtProvider = new JwtProvider(
			new JwtProperties("test-only-jwt-secret-0123456789-0123456789", Duration.ofHours(1), Duration.ofDays(14), "-"),
			clock);

	AuthService service;
	Member member;

	@BeforeEach
	void setUp() {
		service = new AuthService(memberRepository, refreshTokenRepository, jwtProvider, encoder, clock);
		member = Member.create("dev@example.com", "password1234", "닉네임", encoder);
		ReflectionTestUtils.setField(member, "id", 1L);
	}

	@Test
	void 로그인하면_토큰을_발급하고_refresh_token_해시를_저장한다() {
		given(memberRepository.findByEmail("dev@example.com")).willReturn(Optional.of(member));

		LoginResult result = service.login(new LoginRequest("dev@example.com", "password1234"));

		assertThat(jwtProvider.parseAccessToken(result.tokens().accessToken().value())).isEqualTo(1L);
		assertThat(result.member().nickname()).isEqualTo("닉네임");
		ArgumentCaptor<RefreshToken> saved = ArgumentCaptor.forClass(RefreshToken.class);
		verify(refreshTokenRepository).save(saved.capture());
		assertThat(saved.getValue().getTokenHash()).isEqualTo(RefreshToken.hash(result.tokens().refreshToken()));
		assertThat(saved.getValue().getExpiresAt()).isEqualTo(LocalDateTime.of(2026, 12, 27, 14, 0));
	}

	@Test
	void 비밀번호가_틀리면_LOGIN_FAILED() {
		given(memberRepository.findByEmail("dev@example.com")).willReturn(Optional.of(member));

		assertThatThrownBy(() -> service.login(new LoginRequest("dev@example.com", "wrong-password")))
				.extracting("errorCode").isEqualTo(ErrorCode.LOGIN_FAILED);
		verify(refreshTokenRepository, never()).save(any());
	}

	@Test
	void 없는_이메일도_같은_LOGIN_FAILED() {
		given(memberRepository.findByEmail("none@example.com")).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.login(new LoginRequest("none@example.com", "password1234")))
				.extracting("errorCode").isEqualTo(ErrorCode.LOGIN_FAILED);
	}

	@Test
	void 재발급하면_쓰던_토큰을_지우고_새_토큰으로_바꾼다() {
		String oldToken = jwtProvider.createRefreshToken(1L);
		RefreshToken stored = RefreshToken.issue(member, oldToken, LocalDateTime.of(2026, 12, 27, 14, 0));
		given(refreshTokenRepository.findByTokenHash(RefreshToken.hash(oldToken))).willReturn(Optional.of(stored));

		IssuedTokens tokens = service.reissue(oldToken);

		verify(refreshTokenRepository).delete(stored);
		assertThat(tokens.refreshToken()).isNotEqualTo(oldToken);
		assertThat(jwtProvider.parseAccessToken(tokens.accessToken().value())).isEqualTo(1L);
		verify(refreshTokenRepository).save(any(RefreshToken.class));
	}

	@Test
	void 이미_교체된_토큰이_오면_그_회원의_토큰을_모두_지운다() {
		String reusedToken = jwtProvider.createRefreshToken(1L);
		given(refreshTokenRepository.findByTokenHash(RefreshToken.hash(reusedToken))).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.reissue(reusedToken))
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);
		verify(refreshTokenRepository).deleteAllByMemberId(1L);
		verify(refreshTokenRepository, never()).save(any());
	}

	@Test
	void DB에서_만료된_토큰이면_지우고_거부한다() {
		String token = jwtProvider.createRefreshToken(1L);
		RefreshToken stored = RefreshToken.issue(member, token, LocalDateTime.of(2026, 12, 13, 14, 0));
		given(refreshTokenRepository.findByTokenHash(RefreshToken.hash(token))).willReturn(Optional.of(stored));

		assertThatThrownBy(() -> service.reissue(token))
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);
		verify(refreshTokenRepository).delete(stored);
		verify(refreshTokenRepository, never()).save(any());
	}

	@Test
	void 쿠키가_없거나_잘못된_토큰이면_INVALID_REFRESH_TOKEN() {
		assertThatThrownBy(() -> service.reissue(null))
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);
		assertThatThrownBy(() -> service.reissue("garbage"))
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);
		verifyNoInteractions(refreshTokenRepository);
	}

	@Test
	void 로그아웃하면_그_토큰만_지운다() {
		service.logout("raw-token");

		verify(refreshTokenRepository).deleteByTokenHash(RefreshToken.hash("raw-token"));
	}

	@Test
	void 쿠키_없이_로그아웃해도_성공한다() {
		service.logout(null);
		service.logout(" ");

		verifyNoInteractions(refreshTokenRepository);
	}

	@Test
	void 만료된_토큰_정리는_지금_시각_기준() {
		given(refreshTokenRepository.deleteAllExpired(LocalDateTime.of(2026, 12, 13, 14, 0))).willReturn(3);

		assertThat(service.deleteExpiredRefreshTokens()).isEqualTo(3);
	}

}
