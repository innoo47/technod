package com.technod.learning.repository;

/** 스택별 본문 수(전체 또는 완료한 것). 0인 스택은 결과에 없다. */
public record StackLessonCount(Long stackId, long lessonCount) {
}
