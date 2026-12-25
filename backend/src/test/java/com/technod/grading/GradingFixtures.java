package com.technod.grading;

import java.util.List;

/** 채점 테스트에서 함께 쓰는 값. */
public final class GradingFixtures {

	public static final GradingRequest REQUEST = new GradingRequest("Java", "MEDIUM", "HashMap은 스레드에 안전한가요?",
			"[필수 포인트]\n1. 동기화되지 않는다.", "안전하지 않아요. 동기화를 하지 않기 때문이에요.");

	public static final GradingResult RESULT = new GradingResult(78, "핵심은 맞지만 예시가 부족해요.",
			List.of("동기화 여부를 정확히 짚었어요."), List.of("값이 사라지는 상황을 예로 들어 보세요."), "ConcurrentHashMap은 어떻게 다른가요?");

	private GradingFixtures() {
	}

}
