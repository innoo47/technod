package com.technod.member.dto;

/** 로그인 응답. refresh token은 본문에 넣지 않고 쿠키로만 보낸다. */
public record LoginResponse(String accessToken, long expiresIn, MemberSummaryResponse member) {
}
