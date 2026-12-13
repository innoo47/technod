package com.technod.member.dto;

/** 토큰 재발급 응답. refresh token은 본문에 넣지 않고 쿠키로만 보낸다. */
public record TokenResponse(String accessToken, long expiresIn) {
}
