package com.technod.member.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.global.security.JwtProvider;
import com.technod.member.domain.Member;
import com.technod.member.domain.RefreshToken;
import com.technod.member.dto.LoginRequest;
import com.technod.member.dto.MemberSummaryResponse;
import com.technod.member.repository.MemberRepository;
import com.technod.member.repository.RefreshTokenRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 로그인, 토큰 재발급, 로그아웃(SRP: 토큰만 다룬다. 회원 정보는 {@link MemberService}).
 *
 * <p>refresh token은 재발급할 때마다 새 토큰으로 바꾼다(rotation). 이미 바뀐 토큰이 다시 들어오면 탈취로 보고
 * 그 회원의 refresh token을 모두 지운다.
 */
@Service
public class AuthService {

	private final MemberRepository memberRepository;
	private final RefreshTokenRepository refreshTokenRepository;
	private final JwtProvider jwtProvider;
	private final PasswordEncoder passwordEncoder;
	private final Clock clock;

	public AuthService(MemberRepository memberRepository, RefreshTokenRepository refreshTokenRepository,
			JwtProvider jwtProvider, PasswordEncoder passwordEncoder, Clock clock) {
		this.memberRepository = memberRepository;
		this.refreshTokenRepository = refreshTokenRepository;
		this.jwtProvider = jwtProvider;
		this.passwordEncoder = passwordEncoder;
		this.clock = clock;
	}

	/** 이메일이 없을 때와 비밀번호가 틀렸을 때를 구분하지 않고 같은 오류를 낸다. */
	@Transactional
	public LoginResult login(LoginRequest request) {
		Member member = memberRepository.findByEmail(request.email())
				.filter(found -> found.matchesPassword(request.password(), passwordEncoder))
				.orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));
		return new LoginResult(issueTokens(member), MemberSummaryResponse.from(member));
	}

	/**
	 * refresh token을 새 토큰으로 바꾸고 access token을 다시 발급한다.
	 * 실패해도 재사용 감지로 지운 토큰은 그대로 지워져야 하므로 {@link BusinessException}에는 롤백하지 않는다.
	 */
	@Transactional(noRollbackFor = BusinessException.class)
	public IssuedTokens reissue(String rawRefreshToken) {
		if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
			throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
		}
		Long memberId = jwtProvider.parseRefreshToken(rawRefreshToken);
		Optional<RefreshToken> stored = refreshTokenRepository.findByTokenHash(RefreshToken.hash(rawRefreshToken));
		if (stored.isEmpty()) {
			// 서명은 맞는데 DB에 없다 = 이미 교체된 토큰이 다시 쓰였다. 탈취로 보고 모두 로그아웃시킨다.
			refreshTokenRepository.deleteAllByMemberId(memberId);
			throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
		}
		RefreshToken token = stored.get();
		refreshTokenRepository.delete(token);
		if (token.isExpired(now())) {
			throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
		}
		return issueTokens(token.getMember());
	}

	/** 쿠키의 refresh token을 지운다. 토큰이 없거나 이미 지워졌어도 그대로 성공한다. */
	@Transactional
	public void logout(String rawRefreshToken) {
		if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
			return;
		}
		refreshTokenRepository.deleteByTokenHash(RefreshToken.hash(rawRefreshToken));
	}

	/** 만료된 refresh token 행을 지운다. 지운 개수를 돌려준다. */
	@Transactional
	public int deleteExpiredRefreshTokens() {
		return refreshTokenRepository.deleteAllExpired(now());
	}

	private IssuedTokens issueTokens(Member member) {
		String refreshToken = jwtProvider.createRefreshToken(member.getId());
		LocalDateTime expiresAt = LocalDateTime.ofInstant(jwtProvider.refreshTokenExpiresAt(), clock.getZone());
		refreshTokenRepository.save(RefreshToken.issue(member, refreshToken, expiresAt));
		return new IssuedTokens(jwtProvider.createAccessToken(member.getId()), refreshToken);
	}

	private LocalDateTime now() {
		return LocalDateTime.now(clock);
	}

}
