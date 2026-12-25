package com.technod.member.domain;

/** 회원이 탈퇴했음을 알리는 이벤트(옵저버). 무엇을 정리할지는 받는 쪽이 정한다. */
public record MemberWithdrawnEvent(Long memberId) {
}
