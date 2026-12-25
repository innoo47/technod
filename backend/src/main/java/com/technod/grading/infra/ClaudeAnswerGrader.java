package com.technod.grading.infra;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.anthropic.client.AnthropicClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.errors.AnthropicInvalidDataException;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaCacheControlEphemeral;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.BetaTextBlockParam;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.anthropic.models.beta.messages.StructuredMessage;
import com.anthropic.models.beta.messages.StructuredMessageCreateParams;
import com.anthropic.models.beta.messages.StructuredOutputConfig;
import com.technod.grading.AnswerGrader;
import com.technod.grading.GradingFailedException;
import com.technod.grading.GradingRequest;
import com.technod.grading.GradingResult;
import lombok.extern.slf4j.Slf4j;

/** Claude Messages API로 채점한다. SDK의 요청·응답을 우리 형식으로 바꾸는 어댑터다. */
@Slf4j
class ClaudeAnswerGrader implements AnswerGrader {

	private final AnthropicClient client;
	private final ClaudeProperties properties;
	private final GradingPromptFactory promptFactory;
	private final GradingResultParser parser;

	ClaudeAnswerGrader(AnthropicClient client, ClaudeProperties properties, GradingPromptFactory promptFactory,
			GradingResultParser parser) {
		this.client = client;
		this.properties = properties;
		this.promptFactory = promptFactory;
		this.parser = parser;
	}

	@Override
	public GradingResult grade(GradingRequest request) {
		StructuredMessage<GradingOutput> message = call(toParams(request));
		checkStopReason(message);
		return parser.parse(outputOf(message));
	}

	private StructuredMessageCreateParams<GradingOutput> toParams(GradingRequest request) {
		return MessageCreateParams.builder()
				.model(properties.model())
				.maxTokens(properties.maxTokens())
				.systemOfBetaTextBlockParams(List.of(BetaTextBlockParam.builder()
						.text(promptFactory.systemPrompt())
						.cacheControl(BetaCacheControlEphemeral.builder().build())
						.build()))
				.addUserMessage(promptFactory.userMessage(request))
				.addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
				.fallbacksDefault()
				.outputConfig(StructuredOutputConfig.<GradingOutput>builder()
						.format(GradingOutput.class)
						.effort(BetaOutputConfig.Effort.of(properties.effort()))
						.build())
				.build();
	}

	/**
	 * SDK는 시간 초과도 다시 시도하므로, 동기 호출이면 제한 시간의 몇 배를 기다리게 된다.
	 * 비동기로 부르고 전체 시간을 직접 제한한다. 시간이 지나면 취소해 남은 재시도도 막는다.
	 */
	private StructuredMessage<GradingOutput> call(StructuredMessageCreateParams<GradingOutput> params) {
		CompletableFuture<StructuredMessage<GradingOutput>> response = null;
		try {
			response = client.async().beta().messages().create(params);
			return response.get(properties.timeout().toMillis(), TimeUnit.MILLISECONDS);
		}
		catch (TimeoutException e) {
			response.cancel(true);
			throw failed("제한 시간 초과", e);
		}
		catch (InterruptedException e) {
			response.cancel(true);
			Thread.currentThread().interrupt();
			throw failed("기다리던 중 중단됨", e);
		}
		catch (ExecutionException e) {
			throw failed("호출 실패", e.getCause());
		}
		catch (AnthropicException e) {
			throw failed("호출 실패", e);
		}
	}

	private void checkStopReason(StructuredMessage<GradingOutput> message) {
		BetaStopReason stopReason = message.stopReason().orElse(null);
		if (BetaStopReason.MAX_TOKENS.equals(stopReason)) {
			throw GradingFailedException.retryable("응답이 max_tokens에서 잘렸다", null);
		}
		if (!BetaStopReason.END_TURN.equals(stopReason)) {
			throw failed("정상 종료가 아님(" + stopReason + ")", null);
		}
	}

	/** 대체 모델로 넘어간 응답은 앞에 거절된 모델의 블록이 남을 수 있어 마지막 텍스트를 쓴다. */
	private GradingOutput outputOf(StructuredMessage<GradingOutput> message) {
		try {
			return message.content().stream()
					.flatMap(block -> block.text().stream())
					.reduce((first, last) -> last)
					.orElseThrow(() -> GradingFailedException.retryable("응답에 텍스트가 없다", null))
					.text();
		}
		catch (AnthropicInvalidDataException e) {
			throw GradingFailedException.retryable("응답이 정한 형식이 아니다", e);
		}
	}

	private GradingFailedException failed(String reason, Throwable cause) {
		log.warn("Claude 채점 실패: {}", reason, cause);
		return GradingFailedException.fatal(reason, cause);
	}

}
