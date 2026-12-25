package com.technod.learning.controller;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.technod.global.config.SecurityConfig;
import com.technod.global.config.TimeConfig;
import com.technod.global.security.JwtProperties;
import com.technod.global.security.JwtProvider;
import com.technod.learning.dto.QuizSubmissionRequest;
import com.technod.learning.dto.QuizSubmissionResponse;
import com.technod.learning.service.LessonService;
import com.technod.learning.service.QuizService;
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

@WebMvcTest(LessonController.class)
@Import({SecurityConfig.class, JwtProvider.class, TimeConfig.class})
@EnableConfigurationProperties(JwtProperties.class)
class LessonControllerTest {

	@Autowired
	MockMvc mvc;
	@Autowired
	JwtProvider jwtProvider;
	@MockitoBean
	LessonService lessonService;
	@MockitoBean
	QuizService quizService;

	@Test
	void 답을_제출하면_문제별_결과와_완료_여부를_준다() throws Exception {
		given(quizService.submit(1L, "synchronized", new QuizSubmissionRequest(List.of(1, 2))))
				.willReturn(new QuizSubmissionResponse(
						List.of(new QuizSubmissionResponse.Result(false, null, "힌트", "thread")), false));

		submit("{\"answers\":[1,2]}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.results[0].correct").value(false))
				.andExpect(jsonPath("$.results[0].hint").value("힌트"))
				.andExpect(jsonPath("$.results[0].basicSlug").value("thread"))
				.andExpect(jsonPath("$.completed").value(false));
	}

	@ParameterizedTest
	@ValueSource(strings = {"{\"answers\":[]}", "{\"answers\":[1,null]}", "{}", "{\"answers\":[\"a\"]}", ""})
	void 답이_없거나_형식이_틀리면_400(String body) throws Exception {
		submit(body)
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"));
		verifyNoInteractions(quizService);
	}

	private ResultActions submit(String body) throws Exception {
		return mvc.perform(post("/api/lessons/synchronized/quiz-submissions")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtProvider.createAccessToken(1L).value())
				.contentType(MediaType.APPLICATION_JSON).content(body));
	}

}
