package com.technod.learning.domain;

import java.util.List;

import com.technod.global.common.BaseCreatedTimeEntity;
import com.technod.global.common.StringListConverter;
import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
 * 본문의 객관식 확인 문제. 정답 판단은 여기서만 한다(NFR-16).
 *
 * <p>내용이 바뀌면 고치지 않고 새 행으로 바꾼다. 새 행이 옛 행보다 먼저 저장되므로
 * (lesson_id, position)에는 유일 제약을 걸지 않는다.
 */
@Getter
@Entity
@Table(name = "quiz", indexes = @Index(name = "idx_quiz_lesson", columnList = "lesson_id, position"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Quiz extends BaseCreatedTimeEntity {

	public static final int TEXT_MAX_LENGTH = 500;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lesson_id", nullable = false, foreignKey = @ForeignKey(name = "fk_quiz_lesson"))
	private Lesson lesson;

	@Column(nullable = false)
	private int position;

	@Column(nullable = false, length = TEXT_MAX_LENGTH)
	private String question;

	@Convert(converter = StringListConverter.class)
	@Column(nullable = false, columnDefinition = "text")
	private List<String> options;

	/** 1부터 세는 정답 보기 번호. */
	@Column(nullable = false)
	private int answer;

	/** 맞았을 때 보여 주는 설명. */
	@Column(name = "correct_explanation", nullable = false, length = TEXT_MAX_LENGTH)
	private String correctExplanation;

	/** 틀렸을 때 보여 주는 힌트. */
	@Column(nullable = false, length = TEXT_MAX_LENGTH)
	private String hint;

	/** 틀렸을 때 추천하는 기초. */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "basic_id", nullable = false, foreignKey = @ForeignKey(name = "fk_quiz_basic"))
	private Lesson basic;

	private Quiz(String question, List<String> options, int answer, String correctExplanation, String hint,
			Lesson basic) {
		this.question = question;
		this.options = List.copyOf(options);
		this.answer = answer;
		this.correctExplanation = correctExplanation;
		this.hint = hint;
		this.basic = basic;
	}

	public static Quiz create(String question, List<String> options, int answer, String correct, String hint,
			Lesson basic) {
		return new Quiz(question, options, answer, correct, hint, basic);
	}

	void attachTo(Lesson lesson, int position) {
		this.lesson = lesson;
		this.position = position;
	}

	QuizResult grade(int choice) {
		if (choice < 1 || choice > options.size()) {
			throw new BusinessException(ErrorCode.INVALID_INPUT);
		}
		return new QuizResult(this, choice == answer);
	}

}
