package com.technod.grading.infra;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.technod.grading.AnswerGrader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 채점기를 조립한다. 바깥에는 {@link AnswerGrader} 빈 하나만 보인다. */
@Configuration(proxyBeanMethods = false)
class GradingConfig {

	/** API 키가 없어도 서버는 켜진다. 그때는 채점 요청만 실패한다. */
	@Bean(destroyMethod = "close")
	AnthropicClient anthropicClient(ClaudeProperties properties) {
		return clientBuilder(properties).fromEnv().build();
	}

	@Bean
	AnswerGrader answerGrader(AnthropicClient client, ClaudeProperties properties) {
		return new RetryingAnswerGrader(new ClaudeAnswerGrader(client, properties, new GradingPromptFactory(),
				new GradingResultParser()));
	}

	static AnthropicOkHttpClient.Builder clientBuilder(ClaudeProperties properties) {
		return AnthropicOkHttpClient.builder().timeout(properties.timeout());
	}

}
