package com.technod.learning.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import com.technod.global.common.BaseTimeEntity;
import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.question.domain.Question;
import com.technod.question.domain.Stack;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 학습 글 하나(본문 또는 기초). 콘텐츠 파일 하나가 한 행이고, 파일 이름({@code slug})으로 구분한다.
 * 지우지 않고 {@link #deactivate()}로 숨긴다. 회원의 진도가 이 글을 계속 가리키기 때문이다.
 */
@Getter
@Entity
@Table(name = "lesson", uniqueConstraints = @UniqueConstraint(name = "uk_lesson_slug", columnNames = "slug"),
		indexes = @Index(name = "idx_lesson_stack_order", columnList = "stack_id, display_order"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lesson extends BaseTimeEntity {

	public static final int SLUG_MAX_LENGTH = 100;
	public static final int UNIT_MAX_LENGTH = 50;
	public static final int TITLE_MAX_LENGTH = 100;
	public static final int SUMMARY_MAX_LENGTH = 200;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = SLUG_MAX_LENGTH)
	private String slug;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "stack_id", nullable = false, foreignKey = @ForeignKey(name = "fk_lesson_stack"))
	private Stack stack;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private LessonType type;

	/** 목차에서 본문을 묶는 단원. 기초에는 없다. */
	@Column(length = UNIT_MAX_LENGTH)
	private String unit;

	/** 스택 안에서의 순서. 기초에는 없다. */
	@Column(name = "display_order")
	private Integer displayOrder;

	@Column(nullable = false, length = TITLE_MAX_LENGTH)
	private String title;

	@Column(nullable = false, length = SUMMARY_MAX_LENGTH)
	private String summary;

	/** Markdown 원문. */
	@Column(nullable = false, columnDefinition = "text")
	private String body;

	/** 콘텐츠 파일의 SHA-256. 바뀌지 않은 파일을 건너뛰는 데 쓴다. */
	@Column(name = "content_hash", nullable = false, length = 64, columnDefinition = "char(64)")
	private String contentHash;

	/** false면 화면에 나오지 않는다. */
	@Column(nullable = false)
	private boolean active;

	@ManyToMany
	@JoinTable(name = "lesson_basic",
			joinColumns = @JoinColumn(name = "lesson_id", foreignKey = @ForeignKey(name = "fk_lesson_basic_lesson")),
			inverseJoinColumns = @JoinColumn(name = "basic_id",
					foreignKey = @ForeignKey(name = "fk_lesson_basic_basic")))
	@OrderColumn(name = "position", nullable = false)
	private List<Lesson> basics = new ArrayList<>();

	@OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("position")
	private List<Quiz> quizzes = new ArrayList<>();

	@ManyToMany
	@JoinTable(name = "lesson_question",
			joinColumns = @JoinColumn(name = "lesson_id",
					foreignKey = @ForeignKey(name = "fk_lesson_question_lesson")),
			inverseJoinColumns = @JoinColumn(name = "question_id",
					foreignKey = @ForeignKey(name = "fk_lesson_question_question")))
	@OrderColumn(name = "position", nullable = false)
	private List<Question> questions = new ArrayList<>();

	private Lesson(String slug) {
		this.slug = slug;
	}

	public static Lesson main(Stack stack, String slug, String unit, int order, String title, String summary,
			String body, String contentHash) {
		Lesson lesson = new Lesson(slug);
		lesson.updateAsMain(stack, unit, order, title, summary, body, contentHash);
		return lesson;
	}

	public static Lesson basic(Stack stack, String slug, String title, String summary, String body,
			String contentHash) {
		Lesson lesson = new Lesson(slug);
		lesson.updateAsBasic(stack, title, summary, body, contentHash);
		return lesson;
	}

	/** 본문으로 내용을 바꾸고, 숨겨져 있었으면 다시 보이게 한다. */
	public void updateAsMain(Stack stack, String unit, int order, String title, String summary, String body,
			String contentHash) {
		this.type = LessonType.MAIN;
		this.unit = unit;
		this.displayOrder = order;
		update(stack, title, summary, body, contentHash);
	}

	/** 기초로 내용을 바꾸고, 숨겨져 있었으면 다시 보이게 한다. */
	public void updateAsBasic(Stack stack, String title, String summary, String body, String contentHash) {
		this.type = LessonType.BASIC;
		this.unit = null;
		this.displayOrder = null;
		update(stack, title, summary, body, contentHash);
	}

	private void update(Stack stack, String title, String summary, String body, String contentHash) {
		this.stack = stack;
		this.title = title;
		this.summary = summary;
		this.body = body;
		this.contentHash = contentHash;
		this.active = true;
	}

	/** 연결된 기초, 확인 문제, 면접 질문을 통째로 바꾼다. */
	public void replaceRelations(LessonRelations relations) {
		basics.clear();
		basics.addAll(relations.basics());
		questions.clear();
		questions.addAll(relations.questions());
		quizzes.clear();
		for (Quiz quiz : relations.quizzes()) {
			quiz.attachTo(this, quizzes.size());
			quizzes.add(quiz);
		}
	}

	/** 이 내용이 이미 반영돼 있는지. 숨긴 글은 다시 보이게 해야 하므로 최신이 아니다. */
	public boolean isUpToDate(String contentHash) {
		return active && this.contentHash.equals(contentHash);
	}

	/** 글을 숨긴다. 행은 남겨 진도가 계속 이 글을 가리키게 한다. */
	public void deactivate() {
		this.active = false;
	}

	public boolean isMain() {
		return type == LessonType.MAIN;
	}

	/** 확인 문제를 순서대로 채점한다. 답은 1부터 세는 보기 번호다. */
	public List<QuizResult> grade(List<Integer> answers) {
		if (answers.size() != quizzes.size()) {
			throw new BusinessException(ErrorCode.INVALID_INPUT);
		}
		return IntStream.range(0, quizzes.size())
				.mapToObj(index -> quizzes.get(index).grade(answers.get(index)))
				.toList();
	}

}
