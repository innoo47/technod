package com.technod.member.dto;

import com.technod.member.domain.Member;

/**
 * 회원가입 응답, 내 정보 응답.
 *
 * @param profileImageUrl 프로필 사진 주소. 사진 기능(WBS 4.8) 전까지는 항상 {@code null}(기본 아바타)이다.
 */
public record MemberResponse(Long id, String email, String nickname, String profileImageUrl) {

	public static MemberResponse from(Member member) {
		return new MemberResponse(member.getId(), member.getEmail(), member.getNickname(), null);
	}

}
