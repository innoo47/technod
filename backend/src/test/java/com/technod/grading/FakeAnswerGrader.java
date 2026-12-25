package com.technod.grading;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Supplier;

/**
 * 테스트용 채점기. 예약한 응답을 차례로 돌려주고, 없으면 항상 같은 결과를 준다.
 */
public class FakeAnswerGrader implements AnswerGrader {

	private final Deque<Supplier<GradingResult>> replies = new ArrayDeque<>();
	private final List<GradingRequest> requests = new ArrayList<>();

	public FakeAnswerGrader thenReturn(GradingResult result) {
		replies.add(() -> result);
		return this;
	}

	public FakeAnswerGrader thenThrow(GradingFailedException exception) {
		replies.add(() -> {
			throw exception;
		});
		return this;
	}

	@Override
	public GradingResult grade(GradingRequest request) {
		requests.add(request);
		return replies.isEmpty() ? GradingFixtures.RESULT : replies.poll().get();
	}

	/** 지금까지 받은 채점 요청. */
	public List<GradingRequest> requests() {
		return List.copyOf(requests);
	}

}
