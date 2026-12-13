package com.technod.question.domain;

/** 질문 난이도. DB에는 이름 문자열로 저장한다({@code @Enumerated(STRING)}). */
public enum Difficulty {
	EASY, MEDIUM, HARD
}
