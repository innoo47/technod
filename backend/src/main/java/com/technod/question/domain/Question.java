package com.technod.question.domain;

import com.technod.global.common.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 면접 질문. 채점 기준과 모범 답안은 채점 전에는 응답에 넣지 않는다(NFR-04).
 * 지우지 않고 {@link #deactivate()}로 숨긴다. 예전 풀이 기록이 이 질문을 계속 가리키기 때문이다.
 */
@Getter
@Entity
@Table(name = "question", uniqueConstraints = @UniqueConstraint(name = "uk_question_code", columnNames = "code"),
		indexes = @Index(name = "idx_question_stack_active", columnList = "stack_id, active"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Question extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stack_id", nullable = false, foreignKey = @ForeignKey(name = "fk_question_stack"))
	private Stack stack;

	/** 바뀌지 않는 이름(예: java-17). 학습 콘텐츠 파일이 관련 질문을 가리킬 때 쓴다. */
	@Column(nullable = false, length = 50)
	private String code;

	@Column(nullable = false, columnDefinition = "text")
	private String content;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private Difficulty difficulty;

	@Column(name = "grading_criteria", nullable = false, columnDefinition = "text")
	private String gradingCriteria;

	@Column(name = "model_answer", nullable = false, columnDefinition = "text")
	private String modelAnswer;

	/** false면 출제하지 않는다. */
	@Column(nullable = false)
	private boolean active;

	private Question(Stack stack, String code, String content, Difficulty difficulty, String gradingCriteria,
			String modelAnswer) {
		this.stack = stack;
		this.code = code;
		this.content = content;
		this.difficulty = difficulty;
		this.gradingCriteria = gradingCriteria;
		this.modelAnswer = modelAnswer;
		this.active = true;
	}

	/** 출제 중인 상태로 질문을 만든다. */
	public static Question create(Stack stack, String code, String content, Difficulty difficulty,
			String gradingCriteria, String modelAnswer) {
		return new Question(stack, code, content, difficulty, gradingCriteria, modelAnswer);
	}

	/** 출제를 멈춘다. 행은 남겨 풀이 기록과 통계가 그대로 이 질문을 가리키게 한다. */
	public void deactivate() {
		this.active = false;
	}

}
