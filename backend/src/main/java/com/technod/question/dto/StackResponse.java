package com.technod.question.dto;

import com.technod.question.repository.StackQuestionCount;

/** 메인 화면 스택 카드. {@code questionCount}는 출제 중인 질문만 센다. */
public record StackResponse(Long id, String name, String description, long questionCount) {

	public static StackResponse from(StackQuestionCount stack) {
		return new StackResponse(stack.id(), stack.name(), stack.description(), stack.questionCount());
	}

}
