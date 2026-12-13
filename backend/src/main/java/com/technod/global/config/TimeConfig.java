package com.technod.global.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 서비스 전체가 쓰는 시계. 시간대는 {@code technod.zone}(Asia/Seoul)이다.
 * 현재 시각이 필요한 곳은 {@code LocalDateTime.now()} 대신 이 {@link Clock}을 주입받아, 테스트에서 시각을 고정할 수 있게 한다.
 */
@Configuration(proxyBeanMethods = false)
public class TimeConfig {

	@Bean
	Clock clock(@Value("${technod.zone}") ZoneId zone) {
		return Clock.system(zone);
	}

}
