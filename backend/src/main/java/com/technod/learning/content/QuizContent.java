package com.technod.learning.content;

import java.util.List;

/** 파일에 쓴 확인 문제. {@code answer}는 1부터 센다. 아직 검사하지 않은 값이라 비어 있을 수 있다. */
public record QuizContent(String question, List<String> options, int answer, String correct, String hint,
		String basic) {
}
