package com.technod.learning.domain;

/** 확인 문제 하나의 채점 결과. */
public record QuizResult(Quiz quiz, boolean correct) {
}
