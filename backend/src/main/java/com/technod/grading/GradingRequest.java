package com.technod.grading;

/** 채점에 필요한 값. 이 패키지가 다른 도메인을 모르도록 난이도도 이름(문자열)으로 받는다. */
public record GradingRequest(String stackName, String difficulty, String question, String gradingCriteria,
		String answer) {
}
