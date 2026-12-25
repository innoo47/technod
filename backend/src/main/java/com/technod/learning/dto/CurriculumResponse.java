package com.technod.learning.dto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.technod.learning.domain.Lesson;
import com.technod.question.domain.Stack;

/** 학습 목차. {@code nextSlug}는 순서상 완료하지 않은 첫 본문이고, 모두 마쳤으면 null이다. */
public record CurriculumResponse(Long stackId, String stackName, String nextSlug, List<Unit> units) {

	/** 본문을 묶는 단원. */
	public record Unit(String name, List<Item> lessons) {
	}

	/** 목차의 한 줄. */
	public record Item(String slug, String title, String summary, boolean completed) {
	}

	/** {@code lessons}는 화면 순서대로 정렬돼 있어야 한다. */
	public static CurriculumResponse of(Stack stack, List<Lesson> lessons, Set<Long> completedIds) {
		Map<String, List<Item>> units = lessons.stream().collect(Collectors.groupingBy(Lesson::getUnit,
				LinkedHashMap::new,
				Collectors.mapping(lesson -> new Item(lesson.getSlug(), lesson.getTitle(), lesson.getSummary(),
						completedIds.contains(lesson.getId())), Collectors.toList())));
		String nextSlug = lessons.stream()
				.filter(lesson -> !completedIds.contains(lesson.getId()))
				.map(Lesson::getSlug)
				.findFirst().orElse(null);
		return new CurriculumResponse(stack.getId(), stack.getName(), nextSlug, units.entrySet().stream()
				.map(unit -> new Unit(unit.getKey(), unit.getValue()))
				.toList());
	}

}
