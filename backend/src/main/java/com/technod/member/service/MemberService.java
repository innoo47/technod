package com.technod.member.service;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.member.domain.Member;
import com.technod.member.dto.MemberResponse;
import com.technod.member.dto.SignupRequest;
import com.technod.member.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 회원 정보 관리(가입, 이후 WBS 4.8의 수정·탈퇴). 토큰은 다루지 않는다(SRP, 토큰은 {@link AuthService}). */
@Service
public class MemberService {

	private final MemberRepository memberRepository;
	private final PasswordEncoder passwordEncoder;

	public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
		this.memberRepository = memberRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public MemberResponse signup(SignupRequest request) {
		if (memberRepository.existsByEmail(request.email())) {
			throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
		}
		Member member = Member.create(request.email(), request.password(), request.nickname(), passwordEncoder);
		return MemberResponse.from(memberRepository.save(member));
	}

}
