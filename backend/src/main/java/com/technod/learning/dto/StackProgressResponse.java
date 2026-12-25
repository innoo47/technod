package com.technod.learning.dto;

import com.technod.learning.repository.StackLessonCount;

/** 메인 화면의 스택별 완료한 본문 수. 완료한 본문이 없는 스택은 목록에 없다. */
public record StackProgressResponse(Long stackId, long completedCount) {

	public static StackProgressResponse from(StackLessonCount count) {
		return new StackProgressResponse(count.stackId(), count.lessonCount());
	}

}
