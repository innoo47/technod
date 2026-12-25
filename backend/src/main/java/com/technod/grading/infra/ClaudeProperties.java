package com.technod.grading.infra;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * {@code technod.grading.*} 중 Claude 호출에 쓰는 설정값. API 키는 환경 변수 {@code ANTHROPIC_API_KEY}로만 받는다.
 *
 * @param model 모델 ID
 * @param effort 사고 깊이(low, medium, high, xhigh, max)
 * @param maxTokens 사고 토큰까지 포함한 출력 상한
 * @param timeout SDK의 재시도까지 합쳐 채점 호출 한 번을 기다리는 시간
 */
@ConfigurationProperties("technod.grading")
record ClaudeProperties(String model, String effort, long maxTokens, Duration timeout) {
}
