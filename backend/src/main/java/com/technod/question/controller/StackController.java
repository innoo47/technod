package com.technod.question.controller;

import java.util.List;

import com.technod.question.dto.StackResponse;
import com.technod.question.service.QuestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 스택 목록. 로그인 없이 열린 API다(FR-04). */
@RestController
@RequestMapping("/api/stacks")
public class StackController {

	private final QuestionService questionService;

	StackController(QuestionService questionService) {
		this.questionService = questionService;
	}

	@GetMapping
	List<StackResponse> stacks() {
		return questionService.findStacks();
	}

}
