package com.technod.member.service;

import com.technod.global.security.AccessToken;

/**
 * 서비스가 발급한 토큰 한 쌍. refresh token 원문은 컨트롤러가 쿠키로만 내보낸다.
 */
public record IssuedTokens(AccessToken accessToken, String refreshToken) {
}
