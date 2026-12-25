package com.technod.grading.infra;

import static com.technod.grading.GradingFixtures.REQUEST;
import static com.technod.grading.GradingFixtures.RESULT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.Duration;

import com.technod.grading.AnswerGrader;
import com.technod.grading.AnswerGraderContractTest;
import com.technod.grading.GradingFailedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class ClaudeAnswerGraderTest extends AnswerGraderContractTest {

	static final String VALID = JsonMapper.shared().writeValueAsString(RESULT);

	final FakeClaudeServer server = new FakeClaudeServer();

	@AfterEach
	void tearDown() {
		server.close();
	}

	@Override
	protected AnswerGrader succeedingGrader() {
		server.reply(FakeClaudeServer.message("end_turn", VALID));
		return grader(Duration.ofSeconds(10));
	}

	@Override
	protected AnswerGrader failingGrader() {
		server.reply(FakeClaudeServer.error(400));
		return grader(Duration.ofSeconds(10));
	}

	@Test
	void 응답을_채점_결과로_바꾼다() {
		assertThat(succeedingGrader().grade(REQUEST)).isEqualTo(RESULT);
	}

	@Test
	void 설정값과_캐시와_대체_모델과_응답_형식을_담아_한_번_요청한다() {
		succeedingGrader().grade(REQUEST);

		assertThat(server.received()).hasSize(1);
		FakeClaudeServer.Received received = server.received().getFirst();
		JsonNode body = JsonMapper.shared().readTree(received.body());
		assertThat(received.path()).isEqualTo("/v1/messages");
		assertThat(received.beta()).contains("server-side-fallback-2026-07-01");
		assertThat(body.path("model").asString()).isEqualTo("claude-test-model");
		assertThat(body.path("max_tokens").asInt()).isEqualTo(1234);
		assertThat(body.path("fallbacks").asString()).isEqualTo("default");
		assertThat(body.path("system").path(0).path("cache_control").path("type").asString()).isEqualTo("ephemeral");
		assertThat(body.path("system").path(0).path("text").asString()).contains("채점 루브릭");
		assertThat(body.path("output_config").path("effort").asString()).isEqualTo("low");
		JsonNode schema = body.path("output_config").path("format").path("schema");
		assertThat(schema.path("required").valueStream().map(JsonNode::asString))
				.containsExactlyInAnyOrder("score", "summary", "strengths", "improvements", "followUpQuestion");
		assertThat(body.path("messages").toString()).contains(REQUEST.answer()).contains(REQUEST.question());
	}

	@Test
	void 응답이_잘리면_다시_채점할_실패다() {
		server.reply(FakeClaudeServer.message("max_tokens", "{\"score\": 7"));

		assertThat(failure(Duration.ofSeconds(10)).isRetryable()).isTrue();
	}

	@Test
	void 응답_내용이_형식에_맞지_않으면_다시_채점할_실패다() {
		server.reply(FakeClaudeServer.message("end_turn", "채점할 수 없어요"));

		assertThat(failure(Duration.ofSeconds(10)).isRetryable()).isTrue();
	}

	@Test
	void 거절하면_바로_실패한다() {
		server.reply(FakeClaudeServer.message("refusal", VALID));

		assertThat(failure(Duration.ofSeconds(10)).isRetryable()).isFalse();
	}

	@Test
	void 서버_오류는_SDK가_두_번_다시_시도한_뒤_실패한다() {
		server.reply(FakeClaudeServer.error(500));

		assertThat(failure(Duration.ofSeconds(20)).isRetryable()).isFalse();
		assertThat(server.received()).hasSize(3);
	}

	@Test
	void 제한_시간을_넘기면_다시_요청하지_않고_실패한다() throws InterruptedException {
		server.reply(FakeClaudeServer.slow(Duration.ofSeconds(30)));

		assertThat(failure(Duration.ofMillis(500)).isRetryable()).isFalse();

		Thread.sleep(2_000);
		assertThat(server.received()).hasSize(1);
	}

	@Test
	void API_키가_없으면_바로_실패한다() {
		ClaudeProperties properties = new ClaudeProperties("claude-test-model", "low", 1234, Duration.ofSeconds(10));
		AnswerGrader grader = new ClaudeAnswerGrader(
				GradingConfig.clientBuilder(properties).baseUrl(server.url()).build(), properties,
				new GradingPromptFactory(), new GradingResultParser());
		server.reply(FakeClaudeServer.error(401));

		assertThat(catchThrowableOfType(GradingFailedException.class, () -> grader.grade(REQUEST)).isRetryable())
				.isFalse();
	}

	private GradingFailedException failure(Duration timeout) {
		AnswerGrader grader = grader(timeout);
		return catchThrowableOfType(GradingFailedException.class, () -> grader.grade(REQUEST));
	}

	private AnswerGrader grader(Duration timeout) {
		ClaudeProperties properties = new ClaudeProperties("claude-test-model", "low", 1234, timeout);
		return new ClaudeAnswerGrader(
				GradingConfig.clientBuilder(properties).baseUrl(server.url()).apiKey("test-key").build(),
				properties, new GradingPromptFactory(), new GradingResultParser());
	}

}
