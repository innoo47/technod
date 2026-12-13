package com.technod.global.security;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

/**
 * JWT 발급과 검증. access token과 refresh token은 같은 키로 서명하되 {@code typ} 클레임으로 구분해,
 * 한 종류의 토큰을 다른 용도로 쓸 수 없게 한다.
 *
 * <p>refresh token도 회원 ID를 담은 JWT다. 그래서 DB에서 이미 지워진(교체된) 토큰이 다시 들어와도
 * 어느 회원의 토큰인지 알아내 그 회원의 토큰을 모두 지울 수 있다.
 */
@Component
public class JwtProvider {

	private static final String TYPE_CLAIM = "typ";
	private static final String ACCESS = "access";
	private static final String REFRESH = "refresh";

	private final SecretKey key;
	private final Duration accessTokenValidity;
	private final Duration refreshTokenValidity;
	private final Clock clock;
	private final JwtParser parser;

	public JwtProvider(JwtProperties properties, Clock clock) {
		this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
		this.accessTokenValidity = properties.accessTokenValidity();
		this.refreshTokenValidity = properties.refreshTokenValidity();
		this.clock = clock;
		this.parser = Jwts.parser()
				.verifyWith(key)
				.clock(() -> Date.from(clock.instant()))
				.build();
	}

	public AccessToken createAccessToken(Long memberId) {
		String token = create(memberId, ACCESS, accessTokenValidity);
		return new AccessToken(token, accessTokenValidity.toSeconds());
	}

	/** refresh token 원문. 매번 다른 값이 되도록 무작위 ID(jti)를 넣는다. */
	public String createRefreshToken(Long memberId) {
		return create(memberId, REFRESH, refreshTokenValidity);
	}

	/**
	 * access token을 검증하고 회원 ID를 돌려준다.
	 *
	 * @throws BusinessException 만료되면 {@code TOKEN_EXPIRED}, 그 밖의 잘못된 토큰은 {@code UNAUTHORIZED}
	 */
	public Long parseAccessToken(String token) {
		try {
			return memberIdOf(parse(token), ACCESS);
		} catch (ExpiredJwtException e) {
			throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
		} catch (JwtException | IllegalArgumentException e) {
			throw new BusinessException(ErrorCode.UNAUTHORIZED);
		}
	}

	/**
	 * refresh token을 검증하고 회원 ID를 돌려준다.
	 *
	 * @throws BusinessException 만료되거나 잘못된 토큰이면 {@code INVALID_REFRESH_TOKEN}
	 */
	public Long parseRefreshToken(String token) {
		try {
			return memberIdOf(parse(token), REFRESH);
		} catch (JwtException | IllegalArgumentException e) {
			throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
		}
	}

	public Instant refreshTokenExpiresAt() {
		return clock.instant().plus(refreshTokenValidity);
	}

	private String create(Long memberId, String type, Duration validity) {
		Instant now = clock.instant();
		return Jwts.builder()
				.id(UUID.randomUUID().toString())
				.subject(String.valueOf(memberId))
				.claim(TYPE_CLAIM, type)
				.issuedAt(Date.from(now))
				.expiration(Date.from(now.plus(validity)))
				.signWith(key)
				.compact();
	}

	private Claims parse(String token) {
		return parser.parseSignedClaims(token).getPayload();
	}

	private Long memberIdOf(Claims claims, String expectedType) {
		if (!expectedType.equals(claims.get(TYPE_CLAIM, String.class))) {
			throw new JwtException("토큰 종류가 다릅니다: " + expectedType);
		}
		return Long.valueOf(claims.getSubject());
	}

}
