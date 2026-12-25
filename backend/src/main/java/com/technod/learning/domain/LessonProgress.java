package com.technod.learning.domain;

import com.technod.global.common.BaseCreatedTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 회원이 완료한 본문. 한번 완료하면 바꾸지 않으며, {@code created_at}이 완료 시각이다. */
@Getter
@Entity
@Table(name = "lesson_progress", uniqueConstraints = @UniqueConstraint(name = "uk_lesson_progress_member_lesson",
		columnNames = {"member_id", "lesson_id"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LessonProgress extends BaseCreatedTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "member_id", nullable = false)
	private Long memberId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "lesson_id", nullable = false, foreignKey = @ForeignKey(name = "fk_lesson_progress_lesson"))
	private Lesson lesson;

	private LessonProgress(Long memberId, Lesson lesson) {
		this.memberId = memberId;
		this.lesson = lesson;
	}

	public static LessonProgress complete(Long memberId, Lesson lesson) {
		return new LessonProgress(memberId, lesson);
	}

}
