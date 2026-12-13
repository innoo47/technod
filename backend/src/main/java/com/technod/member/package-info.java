/**
 * 회원가입, 로그인, 토큰 재발급, 회원 정보 변경, 탈퇴.
 *
 * <p>토큰 처리는 {@code AuthService}, 회원 정보 관리는 {@code MemberService}가 나눠 맡는다(SRP).
 * 탈퇴할 때는 다른 도메인을 직접 부르지 않고 {@code MemberWithdrawnEvent}만 발행한다(옵저버).
 */
package com.technod.member;
