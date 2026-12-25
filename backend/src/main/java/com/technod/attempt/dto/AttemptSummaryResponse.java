package com.technod.attempt.dto;

import java.time.OffsetDateTime;
import java.time.ZoneId;

import com.technod.attempt.repository.AttemptSummary;

/** 기록 목록의 한 줄. 질문은 앞부분만 보낸다. */
public record AttemptSummaryResponse(Long id, String stackName, String questionPreview, int score,
		OffsetDateTime createdAt) {

	private static final int PREVIEW_LENGTH = 100;

	public static AttemptSummaryResponse of(AttemptSummary attempt, ZoneId zone) {
		return new AttemptSummaryResponse(attempt.id(), attempt.stackName(), preview(attempt.questionContent()),
				attempt.score(), attempt.createdAt().atZone(zone).toOffsetDateTime());
	}

	private static String preview(String content) {
		return content.length() <= PREVIEW_LENGTH ? content : content.substring(0, PREVIEW_LENGTH) + "…";
	}

}
