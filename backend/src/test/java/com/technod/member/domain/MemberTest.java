package com.technod.member.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class MemberTest {

	private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

	@Test
	void 비밀번호는_해시로만_저장한다() {
		Member member = Member.create("dev@example.com", "password1234", "백엔드준비생", encoder);

		assertThat(member.getPasswordHash()).isNotEqualTo("password1234");
		assertThat(member.matchesPassword("password1234", encoder)).isTrue();
		assertThat(member.matchesPassword("wrong-password", encoder)).isFalse();
	}

	@Test
	void 가입하면_프로필_사진은_없다() {
		Member member = Member.create("dev@example.com", "password1234", "닉네임", encoder);

		assertThat(member.getProfileImageKey()).isNull();
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {" ", "한", "열한글자닉네임입니다요"})
	void 닉네임이_2자_미만이거나_10자를_넘으면_거부한다(String nickname) {
		assertThatThrownBy(() -> Member.create("dev@example.com", "password1234", nickname, encoder))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode").isEqualTo(ErrorCode.INVALID_INPUT);
	}

	@ParameterizedTest
	@ValueSource(strings = {"두글", "열글자닉네임이에요"})
	void 닉네임은_2자부터_10자까지_허용한다(String nickname) {
		assertThat(Member.create("dev@example.com", "password1234", nickname, encoder).getNickname())
				.isEqualTo(nickname);
	}

	@Test
	void 비밀번호가_8자_미만이면_거부한다() {
		assertThatThrownBy(() -> Member.create("dev@example.com", "short12", "닉네임", encoder))
				.isInstanceOf(BusinessException.class);
	}

	@Test
	void 비밀번호가_72바이트를_넘으면_거부한다() {
		String tooLong = "가".repeat(25); // 한글은 UTF-8로 3바이트라 75바이트

		assertThatThrownBy(() -> Member.create("dev@example.com", tooLong, "닉네임", encoder))
				.isInstanceOf(BusinessException.class);
	}

	@Test
	void 비밀번호가_null이면_거부한다() {
		assertThatThrownBy(() -> Member.create("dev@example.com", null, "닉네임", encoder))
				.isInstanceOf(BusinessException.class);
	}

}
