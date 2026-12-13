package com.technod.member.domain;

import java.nio.charset.StandardCharsets;

import com.technod.global.common.BaseTimeEntity;
import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 회원. 비밀번호 원문은 저장하지 않고 해시만 둔다.
 * 해시 방식은 {@link PasswordEncoder}를 인자로 받아 쓰므로, 엔티티가 Spring 빈을 주입받지 않는다.
 */
@Getter
@Entity
@Table(name = "member", uniqueConstraints = @UniqueConstraint(name = "uk_member_email", columnNames = "email"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends BaseTimeEntity {

	public static final int NICKNAME_MIN_LENGTH = 2;
	public static final int NICKNAME_MAX_LENGTH = 10;
	public static final int PASSWORD_MIN_LENGTH = 8;
	/** BCrypt는 72바이트까지만 쓰므로 그보다 긴 비밀번호는 받지 않는다. */
	public static final int PASSWORD_MAX_BYTES = 72;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 255)
	private String email;

	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Column(nullable = false, length = NICKNAME_MAX_LENGTH)
	private String nickname;

	/** 프로필 사진의 저장소 키. 없으면 기본 아바타를 쓴다. */
	@Column(name = "profile_image_key", length = 255)
	private String profileImageKey;

	private Member(String email, String passwordHash, String nickname) {
		this.email = email;
		this.passwordHash = passwordHash;
		this.nickname = nickname;
	}

	/** 가입 규칙(닉네임 2~10자, 비밀번호 8자 이상·72바이트 이하)을 확인하고 비밀번호를 해시해 회원을 만든다. */
	public static Member create(String email, String rawPassword, String nickname, PasswordEncoder passwordEncoder) {
		validateNickname(nickname);
		validatePassword(rawPassword);
		return new Member(email, passwordEncoder.encode(rawPassword), nickname);
	}

	public boolean matchesPassword(String rawPassword, PasswordEncoder passwordEncoder) {
		return passwordEncoder.matches(rawPassword, passwordHash);
	}

	private static void validateNickname(String nickname) {
		if (nickname == null || nickname.isBlank()
				|| nickname.length() < NICKNAME_MIN_LENGTH || nickname.length() > NICKNAME_MAX_LENGTH) {
			throw new BusinessException(ErrorCode.INVALID_INPUT);
		}
	}

	private static void validatePassword(String rawPassword) {
		if (rawPassword == null || rawPassword.length() < PASSWORD_MIN_LENGTH
				|| rawPassword.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_BYTES) {
			throw new BusinessException(ErrorCode.INVALID_INPUT);
		}
	}

}
