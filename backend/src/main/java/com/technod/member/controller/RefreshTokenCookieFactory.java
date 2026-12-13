package com.technod.member.controller;

import com.technod.global.security.JwtProperties;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * refresh token 쿠키를 만든다: HttpOnly, Secure, SameSite=Strict, Path=/api/auth.
 * 자바스크립트에서 읽을 수 없고, 인증 API 경로로만 전송된다.
 */
@Component
class RefreshTokenCookieFactory {

	static final String COOKIE_NAME = "refresh_token";
	private static final String PATH = "/api/auth";

	private final JwtProperties jwtProperties;

	RefreshTokenCookieFactory(JwtProperties jwtProperties) {
		this.jwtProperties = jwtProperties;
	}

	ResponseCookie create(String refreshToken) {
		return base(refreshToken).maxAge(jwtProperties.refreshTokenValidity()).build();
	}

	ResponseCookie expire() {
		return base("").maxAge(0).build();
	}

	private ResponseCookie.ResponseCookieBuilder base(String value) {
		return ResponseCookie.from(COOKIE_NAME, value)
				.httpOnly(true)
				.secure(true)
				.sameSite("Strict")
				.path(PATH);
	}

}
