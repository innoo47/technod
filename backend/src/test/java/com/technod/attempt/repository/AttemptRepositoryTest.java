package com.technod.attempt.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import com.technod.attempt.domain.Attempt;
import com.technod.attempt.domain.Feedback;
import com.technod.attempt.domain.Score;
import com.technod.global.config.JpaConfig;
import com.technod.global.config.TimeConfig;
import com.technod.grading.GradingFixtures;
import com.technod.grading.GradingResult;
import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;

@DataJpaTest
@Import({JpaConfig.class, TimeConfig.class})
class AttemptRepositoryTest {

	private static final Long ME = 1L;
	private static final Long OTHER = 2L;

	@Autowired
	AttemptRepository attemptRepository;
	@Autowired
	EntityManager em;

	Stack java;
	Stack db;
	Question javaQuestion;
	Question dbQuestion;

	@BeforeEach
	void setUp() {
		java = persist(Stack.create("Java", "컬렉션, JVM", 1));
		db = persist(Stack.create("DB", "인덱스", 2));
		javaQuestion = persist(Question.create(java, "java-01", "자바 질문", Difficulty.MEDIUM, "기준", "모범 답안"));
		dbQuestion = persist(Question.create(db, "db-01", "DB 질문", Difficulty.HARD, "기준", "모범 답안"));
	}

	@Test
	void 저장한_점수와_피드백을_그대로_읽는다() {
		Attempt saved = save(ME, javaQuestion, 78);
		em.flush();
		em.clear();

		Attempt found = attemptRepository.findById(saved.getId()).orElseThrow();

		assertThat(found.getScore()).isEqualTo(Score.of(78));
		GradingResult result = GradingFixtures.RESULT;
		assertThat(found.getFeedback()).isEqualTo(new Feedback(result.summary(), result.strengths(),
				result.improvements(), result.followUpQuestion()));
		assertThat(found.getCreatedAt()).isNotNull();
	}

	@Test
	void 내_기록만_최신순으로_찾는다() {
		Attempt oldest = save(ME, javaQuestion, 50);
		Attempt newest = save(ME, dbQuestion, 60);
		Attempt middle = save(ME, javaQuestion, 70);
		save(OTHER, javaQuestion, 80);
		// 저장 순서(ID)가 아니라 시각으로 정렬하는지 보려고 시각을 엇갈리게 바꾼다
		createdAt(oldest, "2026-11-28T10:00:00");
		createdAt(middle, "2026-11-28T11:00:00");
		createdAt(newest, "2026-11-28T12:00:00");

		Slice<AttemptSummary> slice = attemptRepository.findSummaries(ME, null, PageRequest.of(0, 20));

		assertThat(slice.getContent()).extracting(AttemptSummary::id)
				.containsExactly(newest.getId(), middle.getId(), oldest.getId());
		assertThat(slice.getContent().getFirst())
				.returns("DB", AttemptSummary::stackName)
				.returns("DB 질문", AttemptSummary::questionContent)
				.returns(60, AttemptSummary::score);
	}

	@Test
	void 스택으로_거른다() {
		save(ME, javaQuestion, 50);
		Attempt dbAttempt = save(ME, dbQuestion, 60);

		assertThat(attemptRepository.findSummaries(ME, db.getId(), PageRequest.of(0, 20)).getContent())
				.extracting(AttemptSummary::id).containsExactly(dbAttempt.getId());
	}

	@Test
	void 다음_페이지가_있는지_알려_준다() {
		save(ME, javaQuestion, 50);
		save(ME, javaQuestion, 60);
		save(ME, javaQuestion, 70);

		Slice<AttemptSummary> first = attemptRepository.findSummaries(ME, null, PageRequest.of(0, 2));
		Slice<AttemptSummary> second = attemptRepository.findSummaries(ME, null, PageRequest.of(1, 2));

		assertThat(first.getContent()).hasSize(2);
		assertThat(first.hasNext()).isTrue();
		assertThat(second.getContent()).hasSize(1);
		assertThat(second.hasNext()).isFalse();
	}

	@Test
	void 숨긴_질문의_기록도_남는다() {
		save(ME, javaQuestion, 50);
		javaQuestion.deactivate();

		assertThat(attemptRepository.findSummaries(ME, null, PageRequest.of(0, 20)).getContent()).hasSize(1);
	}

	@Test
	void 상세는_내_기록만_질문과_스택까지_함께_찾는다() {
		Attempt mine = save(ME, javaQuestion, 78);
		em.flush();
		em.clear();

		assertThat(attemptRepository.findByIdAndMemberId(mine.getId(), OTHER)).isEmpty();
		Attempt found = attemptRepository.findByIdAndMemberId(mine.getId(), ME).orElseThrow();
		em.clear();
		// 영속성 컨텍스트 밖에서도 읽히면 한 번에 가져온 것이다
		assertThat(found.getQuestion().getStack().getName()).isEqualTo("Java");
	}

	@Test
	void 한_회원의_기록만_모두_지운다() {
		save(ME, javaQuestion, 50);
		save(ME, dbQuestion, 60);
		Attempt others = save(OTHER, javaQuestion, 70);

		assertThat(attemptRepository.deleteAllByMemberId(ME)).isEqualTo(2);

		assertThat(attemptRepository.findAll()).extracting(Attempt::getId).containsExactly(others.getId());
	}

	private Attempt save(Long memberId, Question question, int score) {
		GradingResult base = GradingFixtures.RESULT;
		return attemptRepository.save(Attempt.create(memberId, question, "답변", new GradingResult(score,
				base.summary(), base.strengths(), base.improvements(), base.followUpQuestion())));
	}

	private void createdAt(Attempt attempt, String createdAt) {
		em.flush();
		em.createNativeQuery("update attempt set created_at = :createdAt where id = :id")
				.setParameter("createdAt", LocalDateTime.parse(createdAt))
				.setParameter("id", attempt.getId())
				.executeUpdate();
	}

	private <T> T persist(T entity) {
		em.persist(entity);
		return entity;
	}

}
