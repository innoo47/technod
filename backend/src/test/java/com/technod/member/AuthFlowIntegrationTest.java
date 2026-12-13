package com.technod.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import com.technod.global.security.JwtProperties;
import com.technod.global.security.JwtProvider;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** 회원가입부터 로그아웃까지 실제 보안 필터와 DB(H2)로 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

	@Autowired
	MockMvc mvc;
	@Autowired
	JsonMapper jsonMapper;
	@Autowired
	JwtProperties jwtProperties;

	@Test
	void 가입_로그인_재발급_재사용감지_로그아웃() throws Exception {
		signup("flow@example.com");
		MvcResult login = login("flow@example.com");
		String access = json(login).get("accessToken").asText();
		Cookie refresh1 = login.getResponse().getCookie("refresh_token");

		// 로그인한 상태면 보안 필터를 통과한다(아직 없는 주소라 404)
		mvc.perform(get("/api/not-yet").header(HttpHeaders.AUTHORIZATION, "Bearer " + access))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("NOT_FOUND"));

		// 재발급: 새 refresh token으로 바뀐다
		MvcResult reissue = mvc.perform(post("/api/auth/reissue").cookie(refresh1))
				.andExpect(status().isOk())
				.andReturn();
		Cookie refresh2 = reissue.getResponse().getCookie("refresh_token");
		assertThat(refresh2.getValue()).isNotEqualTo(refresh1.getValue());

		// 이미 교체된 refresh1을 다시 쓰면 거부하고, 그 회원의 토큰(refresh2 포함)을 모두 지운다
		mvc.perform(post("/api/auth/reissue").cookie(refresh1))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("INVALID_REFRESH_TOKEN"));
		mvc.perform(post("/api/auth/reissue").cookie(refresh2))
				.andExpect(status().isUnauthorized());

		// 다시 로그인 → 로그아웃하면 그 refresh token은 더 쓸 수 없다
		Cookie refresh3 = login("flow@example.com").getResponse().getCookie("refresh_token");
		mvc.perform(post("/api/auth/logout").cookie(refresh3)).andExpect(status().isNoContent());
		mvc.perform(post("/api/auth/reissue").cookie(refresh3)).andExpect(status().isUnauthorized());
	}

	@Test
	void 같은_이메일로_다시_가입하면_409() throws Exception {
		signup("dup@example.com");

		mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
						.content(signupBody("dup@example.com")))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
	}

	@Test
	void 토큰_없이_보호된_API를_부르면_401_UNAUTHORIZED() throws Exception {
		mvc.perform(get("/api/attempts"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
				.andExpect(jsonPath("$.message").value("로그인이 필요해요."));
	}

	@Test
	void 만료된_access_token이면_401_TOKEN_EXPIRED() throws Exception {
		JwtProvider past = new JwtProvider(jwtProperties,
				Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneId.of("Asia/Seoul")));
		String expired = past.createAccessToken(1L).value();

		mvc.perform(get("/api/attempts").header(HttpHeaders.AUTHORIZATION, "Bearer " + expired))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("TOKEN_EXPIRED"));
	}

	@Test
	void 잘못된_access_token이면_401_UNAUTHORIZED() throws Exception {
		mvc.perform(get("/api/attempts").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	private void signup(String email) throws Exception {
		mvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON).content(signupBody(email)))
				.andExpect(status().isCreated());
	}

	private MvcResult login(String email) throws Exception {
		return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"email\":\"" + email + "\",\"password\":\"password1234\"}"))
				.andExpect(status().isOk())
				.andReturn();
	}

	private String signupBody(String email) {
		return "{\"email\":\"" + email + "\",\"password\":\"password1234\",\"nickname\":\"테스트\"}";
	}

	private JsonNode json(MvcResult result) throws Exception {
		return jsonMapper.readTree(result.getResponse().getContentAsString());
	}

}
