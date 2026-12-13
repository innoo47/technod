package com.technod.global.security;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * {@code technod.jwt.*} 설정값.
 *
 * @param secret 서명 키(HS256, 32바이트 이상). 운영에서는 환경 변수 {@code JWT_SECRET}으로만 받는다.
 * @param accessTokenValidity access token 유효 기간(1시간)
 * @param refreshTokenValidity refresh token 유효 기간(14일)
 * @param cleanupCron 만료된 refresh token 정리 주기
 */
@ConfigurationProperties("technod.jwt")
public record JwtProperties(
		String secret,
		Duration accessTokenValidity,
		Duration refreshTokenValidity,
		String cleanupCron) {
}
