package com.technod.question.controller;

import java.util.List;

import com.technod.question.dto.QuestionResponse;
import com.technod.question.service.QuestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** 질문 출제와 다시 풀기. 로그인이 필요하다. */
@RestController
public class QuestionController {

	private final QuestionService questionService;

	QuestionController(QuestionService questionService) {
		this.questionService = questionService;
	}

	@GetMapping("/api/stacks/{stackId}/questions")
	List<QuestionResponse> questionsToSolve(@PathVariable Long stackId) {
		return questionService.findQuestionsToSolve(stackId);
	}

	@GetMapping("/api/questions/{questionId}")
	QuestionResponse question(@PathVariable Long questionId) {
		return questionService.findQuestion(questionId);
	}

}
