package com.technod.attempt.repository;

import java.time.LocalDateTime;

/** 기록 목록 조회 결과. 답변과 피드백 같은 긴 글은 빼고 목록에 필요한 값만 가져온다. */
public record AttemptSummary(Long id, String stackName, String questionContent, int score, LocalDateTime createdAt) {
}
