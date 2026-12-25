package com.technod.attempt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicBoolean;

import com.technod.attempt.domain.Attempt;
import com.technod.attempt.repository.AttemptRepository;
import com.technod.global.security.JwtProvider;
import com.technod.grading.AnswerGrader;
import com.technod.grading.GradingFailedException;
import com.technod.grading.GradingFixtures;
import com.technod.member.domain.MemberWithdrawnEvent;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import com.technod.question.repository.QuestionRepository;
import com.technod.question.repository.StackRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 제출 → 저장 → 조회 흐름을 실제 보안 필터와 DB(H2)로 확인한다. 채점기만 가짜다.
 * 트랜잭션 경계를 봐야 하므로 테스트에 {@code @Transactional}을 붙이지 않고 데이터를 직접 지운다.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AttemptFlowIntegrationTest {

	private static final Long ME = 1L;
	private static final Long OTHER = 2L;

	@Autowired
	MockMvc mvc;
	@Autowired
	JwtProvider jwtProvider;
	@Autowired
	StackRepository stackRepository;
	@Autowired
	QuestionRepository questionRepository;
	@Autowired
	AttemptRepository attemptRepository;
	@Autowired
	ApplicationEventPublisher events;
	@Autowired
	TransactionTemplate transaction;
	@MockitoBean
	AnswerGrader answerGrader;

	Question question;

	@BeforeEach
	void setUp() {
		Stack java = stackRepository.save(Stack.create("Java", "컬렉션, JVM", 1));
		question = questionRepository.save(
				Question.create(java, "java-01", "HashMap은 스레드에 안전한가요?", Difficulty.MEDIUM, "비공개 기준", "모범 답안"));
	}

	@AfterEach
	void cleanUp() {
		attemptRepository.deleteAll();
		questionRepository.deleteAll();
		stackRepository.deleteAll();
	}

	@Test
	void 제출한_풀이를_목록과_상세에서_본다() throws Exception {
		given(answerGrader.grade(any())).willReturn(GradingFixtures.RESULT);

		submit()
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.modelAnswer").value("모범 답안"))
				.andExpect(jsonPath("$.gradingCriteria").doesNotExist())
				.andExpect(jsonPath("$.createdAt").value(endsWith("+09:00")));

		Long attemptId = attemptRepository.findAll().getFirst().getId();
		getAs(ME, "/api/attempts")
				.andExpect(jsonPath("$.content[0].id").value(attemptId))
				.andExpect(jsonPath("$.content[0].stackName").value("Java"))
				.andExpect(jsonPath("$.content[0].createdAt").value(endsWith("+09:00")));
		getAs(ME, "/api/attempts/" + attemptId)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.answer").value("내 답변"))
				.andExpect(jsonPath("$.strengths[0]").value(GradingFixtures.RESULT.strengths().getFirst()))
				.andExpect(jsonPath("$.modelAnswer").value("모범 답안"));
	}

	@Test
	void 남의_풀이는_404() throws Exception {
		Attempt others = save(OTHER);

		getAs(ME, "/api/attempts/" + others.getId())
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("ATTEMPT_NOT_FOUND"));
	}

	@Test
	void 채점하는_동안_트랜잭션을_잡지_않는다() throws Exception {
		AtomicBoolean inTransaction = new AtomicBoolean(true);
		given(answerGrader.grade(any())).willAnswer(call -> {
			inTransaction.set(TransactionSynchronizationManager.isActualTransactionActive());
			return GradingFixtures.RESULT;
		});

		submit().andExpect(status().isCreated());

		assertThat(inTransaction).isFalse();
	}

	@Test
	void 채점에_실패하면_풀이가_남지_않는다() throws Exception {
		given(answerGrader.grade(any()))
				.willThrow(GradingFailedException.fatal("시간 초과", null));

		submit().andExpect(status().isServiceUnavailable());

		assertThat(attemptRepository.count()).isZero();
	}

	@Test
	void 회원이_탈퇴하면_그_회원의_풀이만_지운다() {
		save(ME);
		Attempt others = save(OTHER);

		transaction.executeWithoutResult(status -> events.publishEvent(new MemberWithdrawnEvent(ME)));

		assertThat(attemptRepository.findAll()).extracting(Attempt::getId).containsExactly(others.getId());
	}

	@Test
	void 탈퇴가_취소되면_풀이도_그대로_남는다() {
		save(ME);

		transaction.executeWithoutResult(status -> {
			events.publishEvent(new MemberWithdrawnEvent(ME));
			status.setRollbackOnly();
		});

		assertThat(attemptRepository.count()).isEqualTo(1);
	}

	@Test
	void 탈퇴_이벤트는_트랜잭션_안에서만_받는다() {
		assertThatThrownBy(() -> events.publishEvent(new MemberWithdrawnEvent(ME)))
				.isInstanceOf(IllegalTransactionStateException.class);
	}

	private Attempt save(Long memberId) {
		return attemptRepository.save(Attempt.create(memberId, question, "내 답변", GradingFixtures.RESULT));
	}

	private ResultActions submit() throws Exception {
		return mvc.perform(post("/api/attempts").header(HttpHeaders.AUTHORIZATION, bearer(ME))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"questionId\":%d,\"answer\":\"내 답변\"}".formatted(question.getId())));
	}

	private ResultActions getAs(Long memberId, String path) throws Exception {
		return mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, bearer(memberId)));
	}

	private String bearer(Long memberId) {
		return "Bearer " + jwtProvider.createAccessToken(memberId).value();
	}

}
