package com.technod.question.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.technod.global.security.JwtProvider;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import com.technod.question.repository.QuestionRepository;
import com.technod.question.repository.StackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** 스택·질문 API를 실제 보안 필터와 DB(H2)로 확인한다. 인증 여부와 응답에서 빠져야 할 필드를 본다. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class QuestionApiIntegrationTest {

	@Autowired
	MockMvc mvc;
	@Autowired
	JwtProvider jwtProvider;
	@Autowired
	StackRepository stackRepository;
	@Autowired
	QuestionRepository questionRepository;

	Stack java;
	Question shown;
	Question hidden;
	String bearer;

	@BeforeEach
	void setUp() {
		java = stackRepository.save(Stack.create("Java", "컬렉션, JVM", 1));
		shown = questionRepository.save(
				Question.create(java, "java-01", "JVM 메모리 구조를 설명해 주세요.", Difficulty.EASY, "비공개 기준", "비공개 모범 답안"));
		hidden = Question.create(java, "java-02", "숨긴 질문", Difficulty.HARD, "기준", "모범 답안");
		hidden.deactivate();
		questionRepository.save(hidden);
		bearer = "Bearer " + jwtProvider.createAccessToken(1L).value();
	}

	@Test
	void 스택_목록은_로그인_없이_볼_수_있다() throws Exception {
		mvc.perform(get("/api/stacks"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name").value("Java"))
				.andExpect(jsonPath("$[0].questionCount").value(1));
	}

	@Test
	void 질문_출제는_로그인이_필요하다() throws Exception {
		mvc.perform(get("/api/stacks/{id}/questions", java.getId()))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 출제_질문에는_채점_기준과_모범_답안이_없고_숨긴_질문도_없다() throws Exception {
		mvc.perform(get("/api/stacks/{id}/questions", java.getId()).header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(shown.getId()))
				.andExpect(jsonPath("$[0].difficulty").value("EASY"))
				.andExpect(jsonPath("$[0].gradingCriteria").doesNotExist())
				.andExpect(jsonPath("$[0].modelAnswer").doesNotExist());
	}

	@Test
	void 없는_스택이면_404_STACK_NOT_FOUND() throws Exception {
		mvc.perform(get("/api/stacks/{id}/questions", 999_999).header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("STACK_NOT_FOUND"));
	}

	@Test
	void 질문_하나_조회와_숨긴_질문은_404() throws Exception {
		mvc.perform(get("/api/questions/{id}", shown.getId()).header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content").value("JVM 메모리 구조를 설명해 주세요."))
				.andExpect(jsonPath("$.modelAnswer").doesNotExist());
		mvc.perform(get("/api/questions/{id}", hidden.getId()).header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("QUESTION_NOT_FOUND"));
	}

	@Test
	void ID가_숫자가_아니면_400() throws Exception {
		mvc.perform(get("/api/questions/abc").header(HttpHeaders.AUTHORIZATION, bearer))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"));
	}

}
