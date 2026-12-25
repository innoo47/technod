package com.technod.grading.infra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;

import com.technod.grading.GradingFailedException;
import com.technod.grading.GradingResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class GradingResultParserTest {

	final GradingResultParser parser = new GradingResultParser();
	final List<String> one = List.of("하나");

	@ParameterizedTest
	@ValueSource(ints = {0, 100})
	void 경계_점수는_그대로_받는다(int score) {
		assertThat(parser.parse(new GradingOutput(score, "총평", one, one, "질문")))
				.isEqualTo(new GradingResult(score, "총평", one, one, "질문"));
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, 101})
	void 범위를_벗어난_점수는_다시_채점할_실패다(int score) {
		assertRetryable(new GradingOutput(score, "총평", one, one, "질문"));
	}

	@Test
	void 목록이_세_개를_넘으면_앞의_세_개만_쓴다() {
		List<String> four = List.of("1", "2", "3", "4");

		GradingResult result = parser.parse(new GradingOutput(80, "총평", four, four, "질문"));

		assertThat(result.strengths()).containsExactly("1", "2", "3");
		assertThat(result.improvements()).containsExactly("1", "2", "3");
	}

	@Test
	void 빈_항목은_세지_않는다() {
		GradingResult result = parser.parse(new GradingOutput(80, "총평", Arrays.asList(" ", null, "하나"), one, "질문"));

		assertThat(result.strengths()).containsExactly("하나");
	}

	@Test
	void 목록이_비면_다시_채점할_실패다() {
		assertRetryable(new GradingOutput(80, "총평", List.of(), one, "질문"));
		assertRetryable(new GradingOutput(80, "총평", one, List.of(" "), "질문"));
		assertRetryable(new GradingOutput(80, "총평", null, one, "질문"));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"", " "})
	void 총평이나_꼬리_질문이_비면_다시_채점할_실패다(String blank) {
		assertRetryable(new GradingOutput(80, blank, one, one, "질문"));
		assertRetryable(new GradingOutput(80, "총평", one, one, blank));
	}

	@Test
	void 긴_총평과_꼬리_질문은_500자로_자른다() {
		GradingResult result = parser.parse(new GradingOutput(80, "가".repeat(501), one, one, "나".repeat(501)));

		assertThat(result.summary()).isEqualTo("가".repeat(500));
		assertThat(result.followUpQuestion()).isEqualTo("나".repeat(500));
	}

	private void assertRetryable(GradingOutput output) {
		assertThatThrownBy(() -> parser.parse(output))
				.isInstanceOfSatisfying(GradingFailedException.class, e -> assertThat(e.isRetryable()).isTrue());
	}

}
