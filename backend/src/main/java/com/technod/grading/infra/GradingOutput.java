package com.technod.grading.infra;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/** Claude가 돌려줄 구조화된 출력. SDK가 이 record에서 JSON 스키마를 만든다. */
record GradingOutput(
		@JsonPropertyDescription("0~100 사이 정수") int score,
		@JsonPropertyDescription("점수의 이유, 한두 문장") String summary,
		@JsonPropertyDescription("잘한 점 1~3개") List<String> strengths,
		@JsonPropertyDescription("보완할 점 1~3개") List<String> improvements,
		@JsonPropertyDescription("이어질 꼬리 질문 하나") String followUpQuestion) {
}
