package com.technod.member.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.technod.global.config.SecurityConfig;
import com.technod.global.config.TimeConfig;
import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.global.security.AccessToken;
import com.technod.global.security.JwtProperties;
import com.technod.global.security.JwtProvider;
import com.technod.member.dto.MemberResponse;
import com.technod.member.dto.MemberSummaryResponse;
import com.technod.member.service.AuthService;
import com.technod.member.service.IssuedTokens;
import com.technod.member.service.LoginResult;
import com.technod.member.service.MemberService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, JwtProvider.class, TimeConfig.class, RefreshTokenCookieFactory.class})
@EnableConfigurationProperties(JwtProperties.class)
class AuthControllerTest {

	@Autowired
	MockMvc mvc;

	@MockitoBean
	MemberService memberService;
	@MockitoBean
	AuthService authService;

	@Test
	void 회원가입하면_201() throws Exception {
		given(memberService.signup(any())).willReturn(new MemberResponse(1L, "dev@example.com", "백엔드준비생", null));

		mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"dev@example.com","password":"password1234","nickname":"백엔드준비생"}"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nickname").value("백엔드준비생"));
	}

	@Test
	void 입력값이_잘못되면_400과_필드별_사유() throws Exception {
		mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"not-email","password":"short","nickname":"한"}"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"))
				.andExpect(jsonPath("$.errors.length()").value(3))
				.andExpect(jsonPath("$.errors[?(@.field == 'nickname')].reason")
						.value("닉네임은 2자 이상 10자 이하로 입력해 주세요."));
	}

	@Test
	void 본문이_JSON이_아니면_400() throws Exception {
		mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"))
				.andExpect(jsonPath("$.errors").doesNotExist());
	}

	@Test
	void 이미_가입된_이메일이면_409() throws Exception {
		given(memberService.signup(any())).willThrow(new BusinessException(ErrorCode.DUPLICATE_EMAIL));

		mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"dev@example.com","password":"password1234","nickname":"닉네임"}"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"))
				.andExpect(jsonPath("$.message").value("이미 가입된 이메일이에요. 로그인해 주세요."));
	}

	@Test
	void 로그인하면_access_token은_본문_refresh_token은_HttpOnly_쿠키() throws Exception {
		given(authService.login(any())).willReturn(new LoginResult(
				new IssuedTokens(new AccessToken("access-jwt", 3600), "refresh-jwt"),
				new MemberSummaryResponse(1L, "닉네임", null)));

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"dev@example.com","password":"password1234"}"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").value("access-jwt"))
				.andExpect(jsonPath("$.expiresIn").value(3600))
				.andExpect(jsonPath("$.member.nickname").value("닉네임"))
				.andExpect(jsonPath("$.refreshToken").doesNotExist())
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("refresh_token=refresh-jwt")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Path=/api/auth")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=1209600")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Secure")))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("SameSite=Strict")));
	}

	@Test
	void 로그인_실패는_401_LOGIN_FAILED() throws Exception {
		given(authService.login(any())).willThrow(new BusinessException(ErrorCode.LOGIN_FAILED));

		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"email":"dev@example.com","password":"wrong-password"}"""))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("LOGIN_FAILED"));
	}

	@Test
	void 재발급은_쿠키의_refresh_token으로_한다() throws Exception {
		given(authService.reissue("old-refresh"))
				.willReturn(new IssuedTokens(new AccessToken("new-access", 3600), "new-refresh"));

		mvc.perform(post("/api/auth/reissue").cookie(new Cookie("refresh_token", "old-refresh")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").value("new-access"))
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("refresh_token=new-refresh")));
	}

	@Test
	void 로그아웃하면_204와_쿠키_만료() throws Exception {
		mvc.perform(post("/api/auth/logout").cookie(new Cookie("refresh_token", "old-refresh")))
				.andExpect(status().isNoContent())
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));
		verify(authService).logout("old-refresh");
	}

}
