package com.technod.member.dto;

import com.technod.member.domain.Member;

/**
 * 로그인 응답에 함께 보내는 회원 정보(헤더 표시용). 이메일은 넣지 않는다.
 *
 * @param profileImageUrl 프로필 사진 주소. 사진 기능(WBS 4.8) 전까지는 항상 {@code null}(기본 아바타)이다.
 */
public record MemberSummaryResponse(Long id, String nickname, String profileImageUrl) {

	public static MemberSummaryResponse from(Member member) {
		return new MemberSummaryResponse(member.getId(), member.getNickname(), null);
	}

}
