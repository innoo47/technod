package com.technod.member.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 만료된 refresh token 행을 매일 정리한다(주기: {@code technod.jwt.cleanup-cron}, 시간대: {@code technod.zone}). */
@Slf4j
@Component
public class RefreshTokenCleanupJob {

	private final AuthService authService;

	public RefreshTokenCleanupJob(AuthService authService) {
		this.authService = authService;
	}

	@Scheduled(cron = "${technod.jwt.cleanup-cron}", zone = "${technod.zone}")
	public void deleteExpired() {
		int deleted = authService.deleteExpiredRefreshTokens();
		log.info("만료된 refresh token {}건을 지웠습니다", deleted);
	}

}
