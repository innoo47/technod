package com.technod.learning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import com.technod.attempt.domain.Attempt;
import com.technod.attempt.repository.AttemptRepository;
import com.technod.global.security.JwtProvider;
import com.technod.grading.GradingFixtures;
import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonProgress;
import com.technod.learning.domain.LessonRelations;
import com.technod.learning.repository.LessonProgressRepository;
import com.technod.learning.repository.LessonRepository;
import com.technod.member.domain.MemberWithdrawnEvent;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import com.technod.question.repository.QuestionRepository;
import com.technod.question.repository.StackRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

/** 학습 API를 실제 보안 필터와 DB(H2)로 확인한다. 동시 제출과 롤백을 봐야 하므로 데이터를 직접 지운다. */
@SpringBootTest
@AutoConfigureMockMvc
class LearningFlowIntegrationTest {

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
	LessonRepository lessonRepository;
	@Autowired
	LessonProgressRepository progressRepository;
	@Autowired
	TransactionTemplate transaction;
	@Autowired
	AttemptRepository attemptRepository;
	@Autowired
	ApplicationEventPublisher events;

	Stack java;
	Question question;
	Lesson lesson;

	@BeforeEach
	void setUp() {
		java = stackRepository.save(Stack.create("Java", "컬렉션, JVM", 1));
		question = questionRepository.save(
				Question.create(java, "java-01", "관련 질문", Difficulty.EASY, "비공개 기준", "비공개 모범 답안"));
		Lesson basic = lessonRepository.save(LearningFixtures.basic(java, "thread"));
		lesson = LearningFixtures.main(java, "synchronized", 1);
		lesson.replaceRelations(new LessonRelations(List.of(basic),
				List.of(LearningFixtures.quiz(2, basic), LearningFixtures.quiz(3, basic)), List.of(question)));
		lesson = lessonRepository.save(lesson);
	}

	@AfterEach
	void cleanUp() {
		attemptRepository.deleteAll();
		progressRepository.deleteAll();
		lessonRepository.deleteAll(lessonRepository.findAll().stream().filter(Lesson::isMain).toList());
		lessonRepository.deleteAll();
		questionRepository.deleteAll();
		stackRepository.deleteAll();
	}

	@Test
	void 본문_수는_로그인_없이_볼_수_있다() throws Exception {
		mvc.perform(get("/api/lessons/summary"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].stackId").value(java.getId()))
				.andExpect(jsonPath("$[0].lessonCount").value(1));
	}

	@ParameterizedTest
	@ValueSource(strings = {"/api/lessons/progress", "/api/stacks/1/lessons", "/api/lessons/synchronized"})
	void 나머지는_로그인이_필요하다(String path) throws Exception {
		mvc.perform(get(path))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
	}

	@Test
	void 목차와_진도를_본다() throws Exception {
		getAsMe("/api/stacks/" + java.getId() + "/lessons")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nextSlug").value("synchronized"))
				.andExpect(jsonPath("$.units[0].lessons[0].completed").value(false));

		progressRepository.save(LessonProgress.complete(ME, lesson));

		getAsMe("/api/stacks/" + java.getId() + "/lessons")
				.andExpect(jsonPath("$.nextSlug").isEmpty())
				.andExpect(jsonPath("$.units[0].lessons[0].completed").value(true));
		getAsMe("/api/lessons/progress").andExpect(jsonPath("$[0].completedCount").value(1));
	}

	@Test
	void 완료한_본문을_숨기면_완료_수에서도_빠진다() throws Exception {
		progressRepository.save(LessonProgress.complete(ME, lesson));
		transaction.executeWithoutResult(
				status -> lessonRepository.findBySlug("synchronized").orElseThrow().deactivate());

		getAsMe("/api/lessons/progress").andExpect(jsonPath("$.length()").value(0));
	}

	@Test
	void 본문_응답에는_정답과_채점_기준이_없다() throws Exception {
		String json = getAsMe("/api/lessons/synchronized")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.basics[0].body").value("기초 본문"))
				.andExpect(jsonPath("$.quizzes[0].options.length()").value(3))
				.andExpect(jsonPath("$.questions[0].id").value(question.getId()))
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

		assertThat(json).doesNotContain("answer", "correct", "hint", "gradingCriteria", "modelAnswer",
				"맞은 이유", "힌트", "비공개");
	}

	@Test
	void 기초는_본문처럼_열_수_없다() throws Exception {
		getAsMe("/api/lessons/thread")
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.code").value("LESSON_NOT_FOUND"));
	}

	@Test
	void 다시_풀다가_틀려도_완료가_남는다() throws Exception {
		submit("[2,3]").andExpect(status().isOk()).andExpect(jsonPath("$.completed").value(true));

		submit("[1,3]")
				.andExpect(jsonPath("$.results[0].correct").value(false))
				.andExpect(jsonPath("$.results[0].basicSlug").value("thread"))
				.andExpect(jsonPath("$.completed").value(true));
		assertThat(progressRepository.count()).isEqualTo(1);
	}

	@Test
	void 보기에_없는_번호나_모자란_답은_400() throws Exception {
		for (String answers : List.of("[2,4]", "[2]")) {
			submit(answers).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("INVALID_INPUT"));
		}
	}

	@Test
	void 동시에_제출해도_모두_완료로_응답하고_한_번만_저장한다() throws Exception {
		int threads = 8;
		CountDownLatch start = new CountDownLatch(1);
		try (ExecutorService executor = Executors.newFixedThreadPool(threads)) {
			List<Future<Integer>> statuses = IntStream.range(0, threads).mapToObj(index -> executor.submit(() -> {
				start.await();
				return submit("[2,3]").andReturn().getResponse().getStatus();
			})).toList();
			start.countDown();
			for (Future<Integer> status : statuses) {
				assertThat(status.get()).isEqualTo(200);
			}
		}

		assertThat(progressRepository.count()).isEqualTo(1);
	}

	@Test
	void 회원이_탈퇴하면_그_회원의_진도와_풀이만_지운다() {
		saveRecords(ME);
		saveRecords(OTHER);

		transaction.executeWithoutResult(status -> events.publishEvent(new MemberWithdrawnEvent(ME)));

		assertThat(progressRepository.findAll()).extracting(LessonProgress::getMemberId).containsExactly(OTHER);
		assertThat(attemptRepository.findAll()).extracting(Attempt::getMemberId).containsExactly(OTHER);
	}

	@Test
	void 탈퇴가_취소되면_진도도_그대로_남는다() {
		saveRecords(ME);

		transaction.executeWithoutResult(status -> {
			events.publishEvent(new MemberWithdrawnEvent(ME));
			status.setRollbackOnly();
		});

		assertThat(progressRepository.count()).isEqualTo(1);
	}

	private void saveRecords(Long memberId) {
		progressRepository.save(LessonProgress.complete(memberId, lesson));
		attemptRepository.save(Attempt.create(memberId, question, "답변", GradingFixtures.RESULT));
	}

	private ResultActions submit(String answers) throws Exception {
		return mvc.perform(post("/api/lessons/synchronized/quiz-submissions")
				.header(HttpHeaders.AUTHORIZATION, bearer(ME))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"answers\":" + answers + "}"));
	}

	private ResultActions getAsMe(String path) throws Exception {
		return mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, bearer(ME)));
	}

	private String bearer(Long memberId) {
		return "Bearer " + jwtProvider.createAccessToken(memberId).value();
	}

}
