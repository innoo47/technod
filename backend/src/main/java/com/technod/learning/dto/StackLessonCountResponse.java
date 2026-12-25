package com.technod.learning.dto;

import com.technod.learning.repository.StackLessonCount;

/** 메인 화면의 스택별 본문 수. 본문이 없는 스택은 목록에 없다. */
public record StackLessonCountResponse(Long stackId, long lessonCount) {

	public static StackLessonCountResponse from(StackLessonCount count) {
		return new StackLessonCountResponse(count.stackId(), count.lessonCount());
	}

}
