package com.technod.learning.controller;

import java.util.List;

import com.technod.global.security.LoginMember;
import com.technod.learning.dto.CurriculumResponse;
import com.technod.learning.dto.LessonResponse;
import com.technod.learning.dto.StackLessonCountResponse;
import com.technod.learning.dto.StackProgressResponse;
import com.technod.learning.service.LessonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** 학습 목차와 본문. 스택별 본문 수만 로그인 없이 열려 있다. */
@RestController
public class LessonController {

	private final LessonService lessonService;

	LessonController(LessonService lessonService) {
		this.lessonService = lessonService;
	}

	@GetMapping("/api/lessons/summary")
	List<StackLessonCountResponse> summary() {
		return lessonService.countLessons();
	}

	@GetMapping("/api/lessons/progress")
	List<StackProgressResponse> progress(@LoginMember Long memberId) {
		return lessonService.countCompleted(memberId);
	}

	@GetMapping("/api/stacks/{stackId}/lessons")
	CurriculumResponse curriculum(@LoginMember Long memberId, @PathVariable Long stackId) {
		return lessonService.findCurriculum(memberId, stackId);
	}

	@GetMapping("/api/lessons/{slug}")
	LessonResponse lesson(@LoginMember Long memberId, @PathVariable String slug) {
		return lessonService.findLesson(memberId, slug);
	}

}
