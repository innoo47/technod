package com.technod.question.domain;

import com.technod.global.common.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 면접 스택(Java, DB, ...). enum이 아니라 테이블이라서 새 스택은 행만 추가하면 된다(OCP). */
@Getter
@Entity
@Table(name = "stack", uniqueConstraints = @UniqueConstraint(name = "uk_stack_name", columnNames = "name"))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Stack extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 30)
	private String name;

	@Column(nullable = false, length = 100)
	private String description;

	/** 메인 화면에 나오는 순서. */
	@Column(name = "display_order", nullable = false)
	private int displayOrder;

	private Stack(String name, String description, int displayOrder) {
		this.name = name;
		this.description = description;
		this.displayOrder = displayOrder;
	}

	public static Stack create(String name, String description, int displayOrder) {
		return new Stack(name, description, displayOrder);
	}

}
