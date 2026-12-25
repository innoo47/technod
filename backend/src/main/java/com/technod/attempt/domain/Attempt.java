package com.technod.attempt.domain;

import com.technod.global.common.BaseCreatedTimeEntity;
import com.technod.grading.GradingResult;
import com.technod.question.domain.Question;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 채점까지 끝난 풀이 한 건. 수정하지 않으므로 {@code updated_at}이 없고, {@code created_at}은 채점 완료 시각이다.
 * 회원은 {@code Long memberId}로만 참조해 {@code member} 패키지의 엔티티를 모른다.
 */
@Getter
@Entity
@Table(name = "attempt", indexes = {
		@Index(name = "idx_attempt_member_created", columnList = "member_id, created_at"),
		@Index(name = "idx_attempt_member_question", columnList = "member_id, question_id, created_at")})
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attempt extends BaseCreatedTimeEntity {

	public static final int ANSWER_MAX_LENGTH = 3000;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "member_id", nullable = false)
	private Long memberId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "question_id", nullable = false, foreignKey = @ForeignKey(name = "fk_attempt_question"))
	private Question question;

	@Column(nullable = false, columnDefinition = "text")
	private String answer;

	@Embedded
	private Score score;

	@Embedded
	private Feedback feedback;

	private Attempt(Long memberId, Question question, String answer, Score score, Feedback feedback) {
		this.memberId = memberId;
		this.question = question;
		this.answer = answer;
		this.score = score;
		this.feedback = feedback;
	}

	/** 채점 결과를 점수와 피드백으로 바꿔 풀이를 만든다. */
	public static Attempt create(Long memberId, Question question, String answer, GradingResult result) {
		return new Attempt(memberId, question, answer, Score.of(result.score()),
				new Feedback(result.summary(), result.strengths(), result.improvements(), result.followUpQuestion()));
	}

	/** 오답 노트에 들어갈 점수인지. 기준 점수는 설정값({@code technod.wrong-note.threshold})으로 받는다. */
	public boolean isWrong(int threshold) {
		return score.isBelow(threshold);
	}

}
