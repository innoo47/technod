package com.technod.attempt.service;

import java.time.Clock;
import java.time.ZoneId;

import com.technod.attempt.domain.Attempt;
import com.technod.attempt.dto.AttemptDetailResponse;
import com.technod.attempt.dto.AttemptResponse;
import com.technod.attempt.dto.AttemptSummaryResponse;
import com.technod.attempt.dto.SubmitAnswerRequest;
import com.technod.attempt.repository.AttemptRepository;
import com.technod.global.common.PageResponse;
import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.grading.AnswerGrader;
import com.technod.grading.GradingRequest;
import com.technod.grading.GradingResult;
import com.technod.question.domain.Question;
import com.technod.question.repository.QuestionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 답변 제출(채점 → 저장)의 흐름과 풀이 기록 조회. 채점 방식은 {@link AnswerGrader} 뒤에 있어 모른다(DIP). */
@Service
public class AttemptService {

	private final QuestionRepository questionRepository;
	private final AttemptRepository attemptRepository;
	private final AnswerGrader answerGrader;
	private final ZoneId zone;
	private final int wrongNoteThreshold;

	public AttemptService(QuestionRepository questionRepository, AttemptRepository attemptRepository,
			AnswerGrader answerGrader, Clock clock, @Value("${technod.wrong-note.threshold}") int wrongNoteThreshold) {
		this.questionRepository = questionRepository;
		this.attemptRepository = attemptRepository;
		this.answerGrader = answerGrader;
		this.zone = clock.getZone();
		this.wrongNoteThreshold = wrongNoteThreshold;
	}

	/**
	 * 답변을 채점하고 결과를 저장한다. 채점에 실패하면 아무것도 저장하지 않는다.
	 *
	 * <p>일부러 {@code @Transactional}을 붙이지 않는다. 채점(최대 60초) 동안 DB 커넥션을 잡지 않도록
	 * 질문 조회와 저장이 각각 리포지토리의 짧은 트랜잭션으로 끝난다.
	 */
	public AttemptResponse submit(Long memberId, SubmitAnswerRequest request) {
		Question question = questionRepository.findWithStackByIdAndActiveTrue(request.questionId())
				.orElseThrow(() -> new BusinessException(ErrorCode.QUESTION_NOT_FOUND));
		GradingResult result = answerGrader.grade(toGradingRequest(question, request.answer()));
		Attempt attempt = attemptRepository.save(Attempt.create(memberId, question, request.answer(), result));
		return AttemptResponse.of(attempt, attempt.isWrong(wrongNoteThreshold), zone);
	}

	/** 내 풀이 기록(최신순). {@code stackId}가 null이면 모든 스택을 본다. */
	@Transactional(readOnly = true)
	public PageResponse<AttemptSummaryResponse> findAttempts(Long memberId, Long stackId, int page, int size) {
		return PageResponse.of(attemptRepository.findSummaries(memberId, stackId, PageRequest.of(page, size)),
				attempt -> AttemptSummaryResponse.of(attempt, zone));
	}

	/** 풀이 상세. 남의 풀이는 있는지조차 알 수 없게 없는 풀이와 똑같이 응답한다. */
	@Transactional(readOnly = true)
	public AttemptDetailResponse findAttempt(Long memberId, Long attemptId) {
		return attemptRepository.findByIdAndMemberId(attemptId, memberId)
				.map(attempt -> AttemptDetailResponse.of(attempt, zone))
				.orElseThrow(() -> new BusinessException(ErrorCode.ATTEMPT_NOT_FOUND));
	}

	private GradingRequest toGradingRequest(Question question, String answer) {
		return new GradingRequest(question.getStack().getName(), question.getDifficulty().name(),
				question.getContent(), question.getGradingCriteria(), answer);
	}

}
