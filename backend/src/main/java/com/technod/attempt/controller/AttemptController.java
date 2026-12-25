package com.technod.attempt.controller;

import com.technod.attempt.dto.AttemptDetailResponse;
import com.technod.attempt.dto.AttemptResponse;
import com.technod.attempt.dto.AttemptSummaryResponse;
import com.technod.attempt.dto.SubmitAnswerRequest;
import com.technod.attempt.service.AttemptService;
import com.technod.global.common.PageResponse;
import com.technod.global.security.LoginMember;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 답변 제출과 풀이 기록. 로그인이 필요하고, 항상 본인의 기록만 다룬다. */
@RestController
@RequestMapping("/api/attempts")
public class AttemptController {

	private static final int MAX_PAGE_SIZE = 100;

	private final AttemptService attemptService;

	AttemptController(AttemptService attemptService) {
		this.attemptService = attemptService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	AttemptResponse submit(@LoginMember Long memberId, @Valid @RequestBody SubmitAnswerRequest request) {
		return attemptService.submit(memberId, request);
	}

	@GetMapping
	PageResponse<AttemptSummaryResponse> attempts(@LoginMember Long memberId,
			@RequestParam(required = false) Long stackId,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size) {
		return attemptService.findAttempts(memberId, stackId, page, size);
	}

	@GetMapping("/{attemptId}")
	AttemptDetailResponse attempt(@LoginMember Long memberId, @PathVariable Long attemptId) {
		return attemptService.findAttempt(memberId, attemptId);
	}

}
