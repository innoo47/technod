package com.technod.member.service;

import com.technod.member.dto.MemberSummaryResponse;

/** 로그인 결과: 발급한 토큰과 헤더에 보여 줄 회원 정보. */
public record LoginResult(IssuedTokens tokens, MemberSummaryResponse member) {
}
