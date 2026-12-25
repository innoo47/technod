package com.technod.attempt.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.OffsetDateTime;
import java.util.List;

import com.technod.attempt.dto.AttemptResponse;
import com.technod.attempt.dto.SubmitAnswerRequest;
import com.technod.attempt.service.AttemptService;
import com.technod.global.common.PageResponse;
import com.technod.global.config.SecurityConfig;
import com.technod.global.config.TimeConfig;
import com.technod.global.security.JwtProperties;
import com.technod.global.security.JwtProvider;
import com.technod.grading.GradingFailedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(AttemptController.class)
@Import({SecurityConfig.class, JwtProvider.class, TimeConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
class AttemptControllerTest {

	private static final Long ME = 1L;

	@Autowired
	MockMvc mvc;
	@Autowired
	JwtProvider jwtProvider;
	@MockitoBean
	AttemptService attemptService;

	String bearer;

	@BeforeEach
	void setUp() {
		bearer = "Bearer " + jwtProvider.createAccessToken(ME).value();
	}

	@Test
	void 답변을_제출하면_201과_채점_결과() throws Exception {
		given(attemptService.submit(ME, new SubmitAnswerRequest(12L, "내 답변"))).willReturn(
				new AttemptResponse(301L, 12L, 78, "총평", List.of("장점"), List.of("보완"), "꼬리 질문", "모범 답안",
						false, OffsetDateTime.parse("2026-11-28T14:32:00+09:00")));

		submit(12L, "내 답변")
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(301))
				.andExpect(jsonPath("$.score").value(78))
				.andExpect(jsonPath("$.strengths[0]").value("장점"))
				.andExpect(jsonPath("$.followUpQuestion").value("꼬리 질문"))
				.andExpect(jsonPath("$.modelAnswer").value("모범 답안"))
				.andExpect(jsonPath("$.createdAt").value("2026-11-28T14:32:00+09:00"));
	}

	@Test
	void 답변은_3000자까지_받는다() throws Exception {
		submit(12L, "가".repeat(3000)).andExpect(status().isCreated());
	}

	@Test
	void 답변이_3000자를_넘으면_400() throws Exception {
		submit(12L, "가".repeat(3001))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"))
				.andExpect(jsonPath("$.errors[0].field").value("answer"));
		verifyNoInteractions(attemptService);
	}

	@Test
	void 빈_답변이면_400() throws Exception {
		submit(12L, "   ")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].reason").value("답변을 입력해 주세요."));
	}

	@Test
	void 질문_ID가_없으면_400() throws Exception {
		submit(null, "내 답변")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("questionId"));
	}

	@Test
	void 채점에_실패하면_503_GRADING_FAILED() throws Exception {
		given(attemptService.submit(eq(ME), any())).willThrow(GradingFailedException.fatal("시간 초과", null));

		submit(12L, "내 답변")
				.andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.code").value("GRADING_FAILED"));
	}

	@Test
	void 목록은_기본으로_첫_페이지_20개를_준다() throws Exception {
		given(attemptService.findAttempts(ME, null, 0, 20)).willReturn(new PageResponse<>(List.of(), 0, 20, false));

		mvc.perform(get("/api/attempts").header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").isArray())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(20))
				.andExpect(jsonPath("$.hasNext").value(false));
	}

	@Test
	void 목록을_스택과_페이지로_거른다() throws Exception {
		mvc.perform(get("/api/attempts?stackId=5&page=2&size=100").header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isOk());

		verify(attemptService).findAttempts(ME, 5L, 2, 100);
	}

	@ParameterizedTest
	@ValueSource(strings = {"page=-1", "size=0", "size=101", "page=abc"})
	void 페이지_값이_잘못되면_400(String query) throws Exception {
		mvc.perform(get("/api/attempts?" + query).header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"));
	}

	@Test
	void 로그인하지_않으면_401() throws Exception {
		mvc.perform(get("/api/attempts"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	private ResultActions submit(Long questionId, String answer) throws Exception {
		return mvc.perform(post("/api/attempts").header(HttpHeaders.AUTHORIZATION, bearer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"questionId\":%s,\"answer\":\"%s\"}".formatted(questionId, answer)));
	}

}
