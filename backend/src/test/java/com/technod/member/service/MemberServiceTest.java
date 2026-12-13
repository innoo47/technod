package com.technod.member.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.technod.global.error.ErrorCode;
import com.technod.member.domain.Member;
import com.technod.member.dto.MemberResponse;
import com.technod.member.dto.SignupRequest;
import com.technod.member.repository.MemberRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

	@Mock
	MemberRepository memberRepository;

	@Test
	void 가입하면_회원을_저장하고_정보를_돌려준다() {
		MemberService service = new MemberService(memberRepository, new BCryptPasswordEncoder(4));
		given(memberRepository.existsByEmail("dev@example.com")).willReturn(false);
		given(memberRepository.save(any(Member.class))).willAnswer(invocation -> invocation.getArgument(0));

		MemberResponse response = service.signup(new SignupRequest("dev@example.com", "password1234", "백엔드준비생"));

		assertThat(response.email()).isEqualTo("dev@example.com");
		assertThat(response.nickname()).isEqualTo("백엔드준비생");
		assertThat(response.profileImageUrl()).isNull();
	}

	@Test
	void 이미_가입된_이메일이면_DUPLICATE_EMAIL() {
		MemberService service = new MemberService(memberRepository, new BCryptPasswordEncoder(4));
		given(memberRepository.existsByEmail("dev@example.com")).willReturn(true);

		assertThatThrownBy(() -> service.signup(new SignupRequest("dev@example.com", "password1234", "닉네임")))
				.extracting("errorCode").isEqualTo(ErrorCode.DUPLICATE_EMAIL);
		verify(memberRepository, never()).save(any());
	}

}
