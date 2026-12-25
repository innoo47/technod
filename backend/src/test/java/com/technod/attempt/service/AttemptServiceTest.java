package com.technod.attempt.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import com.technod.attempt.domain.Attempt;
import com.technod.attempt.dto.AttemptDetailResponse;
import com.technod.attempt.dto.AttemptResponse;
import com.technod.attempt.dto.AttemptSummaryResponse;
import com.technod.attempt.dto.SubmitAnswerRequest;
import com.technod.attempt.repository.AttemptRepository;
import com.technod.attempt.repository.AttemptSummary;
import com.technod.global.common.PageResponse;
import com.technod.global.error.ErrorCode;
import com.technod.grading.FakeAnswerGrader;
import com.technod.grading.GradingFailedException;
import com.technod.grading.GradingFixtures;
import com.technod.grading.GradingRequest;
import com.technod.grading.GradingResult;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import com.technod.question.repository.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AttemptServiceTest {

	private static final Long ME = 1L;
	private static final LocalDateTime GRADED_AT = LocalDateTime.of(2026, 11, 28, 14, 32);
	private static final OffsetDateTime GRADED_AT_SEOUL = OffsetDateTime.parse("2026-11-28T14:32:00+09:00");

	@Mock
	QuestionRepository questionRepository;
	@Mock
	AttemptRepository attemptRepository;

	final FakeAnswerGrader grader = new FakeAnswerGrader();
	final Question question = question();
	AttemptService service;

	@BeforeEach
	void setUp() {
		service = new AttemptService(questionRepository, attemptRepository, grader,
				Clock.system(ZoneId.of("Asia/Seoul")), 70);
	}

	@Test
	void 답변을_채점해_저장하고_모범_답안과_함께_돌려준다() {
		givenQuestion();
		givenSaveSucceeds();

		AttemptResponse response = service.submit(ME, new SubmitAnswerRequest(12L, "내 답변"));

		GradingResult result = GradingFixtures.RESULT;
		assertThat(response).isEqualTo(new AttemptResponse(301L, 12L, result.score(), result.summary(),
				result.strengths(), result.improvements(), result.followUpQuestion(), "모범 답안", false,
				GRADED_AT_SEOUL));
	}

	@Test
	void 질문의_채점_기준과_답변으로_채점을_요청한다() {
		givenQuestion();
		givenSaveSucceeds();

		service.submit(ME, new SubmitAnswerRequest(12L, "내 답변"));

		assertThat(grader.requests())
				.containsExactly(new GradingRequest("Java", "MEDIUM", "질문", "채점 기준", "내 답변"));
	}

	@Test
	void 기준_점수_미만이면_오답_노트_대상이라고_알려_준다() {
		givenQuestion();
		givenSaveSucceeds();
		grader.thenReturn(new GradingResult(69, "총평", List.of("장점"), List.of("보완"), "꼬리 질문"));

		assertThat(service.submit(ME, new SubmitAnswerRequest(12L, "내 답변")).wrongNote()).isTrue();
	}

	@Test
	void 없거나_숨긴_질문이면_채점하지_않는다() {
		given(questionRepository.findWithStackByIdAndActiveTrue(12L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.submit(ME, new SubmitAnswerRequest(12L, "내 답변")))
				.extracting("errorCode").isEqualTo(ErrorCode.QUESTION_NOT_FOUND);
		assertThat(grader.requests()).isEmpty();
	}

	@Test
	void 채점에_실패하면_풀이를_저장하지_않는다() {
		givenQuestion();
		grader.thenThrow(GradingFailedException.fatal("시간 초과", null));

		assertThatThrownBy(() -> service.submit(ME, new SubmitAnswerRequest(12L, "내 답변")))
				.extracting("errorCode").isEqualTo(ErrorCode.GRADING_FAILED);
		verify(attemptRepository, never()).save(any());
	}

	@Test
	void 기록_목록은_질문을_100자까지만_미리_보여_준다() {
		PageRequest page = PageRequest.of(0, 2);
		given(attemptRepository.findSummaries(ME, 5L, page)).willReturn(new SliceImpl<>(List.of(
				new AttemptSummary(302L, "Java", "가".repeat(101), 78, GRADED_AT),
				new AttemptSummary(301L, "Java", "가".repeat(100), 54, GRADED_AT)), page, true));

		PageResponse<AttemptSummaryResponse> response = service.findAttempts(ME, 5L, 0, 2);

		assertThat(response).isEqualTo(new PageResponse<>(List.of(
				new AttemptSummaryResponse(302L, "Java", "가".repeat(100) + "…", 78, GRADED_AT_SEOUL),
				new AttemptSummaryResponse(301L, "Java", "가".repeat(100), 54, GRADED_AT_SEOUL)), 0, 2, true));
	}

	@Test
	void 풀이_상세를_돌려준다() {
		given(attemptRepository.findByIdAndMemberId(301L, ME))
				.willReturn(Optional.of(graded(Attempt.create(ME, question, "내 답변", GradingFixtures.RESULT))));

		GradingResult result = GradingFixtures.RESULT;
		assertThat(service.findAttempt(ME, 301L)).isEqualTo(new AttemptDetailResponse(301L, 12L, "Java",
				Difficulty.MEDIUM, "질문", "내 답변", result.score(), result.summary(), result.strengths(),
				result.improvements(), result.followUpQuestion(), "모범 답안", GRADED_AT_SEOUL));
	}

	@Test
	void 내_기록이_아니면_ATTEMPT_NOT_FOUND() {
		given(attemptRepository.findByIdAndMemberId(301L, ME)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.findAttempt(ME, 301L))
				.extracting("errorCode").isEqualTo(ErrorCode.ATTEMPT_NOT_FOUND);
	}

	private void givenQuestion() {
		given(questionRepository.findWithStackByIdAndActiveTrue(12L)).willReturn(Optional.of(question));
	}

	private void givenSaveSucceeds() {
		given(attemptRepository.save(any())).willAnswer(call -> graded(call.getArgument(0)));
	}

	/** 저장할 때 채워지는 ID와 시각을 넣는다. */
	private static Attempt graded(Attempt attempt) {
		ReflectionTestUtils.setField(attempt, "id", 301L);
		ReflectionTestUtils.setField(attempt, "createdAt", GRADED_AT);
		return attempt;
	}

	private static Question question() {
		Question question = Question.create(Stack.create("Java", "컬렉션, JVM", 1), "java-01", "질문", Difficulty.MEDIUM,
				"채점 기준", "모범 답안");
		ReflectionTestUtils.setField(question, "id", 12L);
		return question;
	}

}
