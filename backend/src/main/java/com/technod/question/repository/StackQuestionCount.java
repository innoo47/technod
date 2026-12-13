package com.technod.question.repository;

/** 스택 목록 조회 결과: 스택 정보와 출제 중인 질문 수. 한 번의 쿼리로 가져와 N+1 조회를 피한다. */
public record StackQuestionCount(Long id, String name, String description, long questionCount) {
}
