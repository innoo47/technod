package com.technod.member.controller;

import com.technod.member.dto.LoginRequest;
import com.technod.member.dto.LoginResponse;
import com.technod.member.dto.MemberResponse;
import com.technod.member.dto.SignupRequest;
import com.technod.member.dto.TokenResponse;
import com.technod.member.service.AuthService;
import com.technod.member.service.IssuedTokens;
import com.technod.member.service.LoginResult;
import com.technod.member.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 회원가입, 로그인, 토큰 재발급, 로그아웃. refresh token은 쿠키로만 주고받는다. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final MemberService memberService;
	private final AuthService authService;
	private final RefreshTokenCookieFactory cookieFactory;

	AuthController(MemberService memberService, AuthService authService, RefreshTokenCookieFactory cookieFactory) {
		this.memberService = memberService;
		this.authService = authService;
		this.cookieFactory = cookieFactory;
	}

	@PostMapping("/signup")
	ResponseEntity<MemberResponse> signup(@Valid @RequestBody SignupRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(memberService.signup(request));
	}

	@PostMapping("/login")
	ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		LoginResult result = authService.login(request);
		IssuedTokens tokens = result.tokens();
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cookieFactory.create(tokens.refreshToken()).toString())
				.body(new LoginResponse(tokens.accessToken().value(), tokens.accessToken().expiresIn(), result.member()));
	}

	@PostMapping("/reissue")
	ResponseEntity<TokenResponse> reissue(
			@CookieValue(name = RefreshTokenCookieFactory.COOKIE_NAME, required = false) String refreshToken) {
		IssuedTokens tokens = authService.reissue(refreshToken);
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cookieFactory.create(tokens.refreshToken()).toString())
				.body(new TokenResponse(tokens.accessToken().value(), tokens.accessToken().expiresIn()));
	}

	@PostMapping("/logout")
	ResponseEntity<Void> logout(
			@CookieValue(name = RefreshTokenCookieFactory.COOKIE_NAME, required = false) String refreshToken) {
		authService.logout(refreshToken);
		return ResponseEntity.noContent()
				.header(HttpHeaders.SET_COOKIE, cookieFactory.expire().toString())
				.build();
	}

}
