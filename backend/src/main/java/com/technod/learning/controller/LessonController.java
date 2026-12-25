package com.technod.learning.controller;

import java.util.List;

import com.technod.global.security.LoginMember;
import com.technod.learning.dto.CurriculumResponse;
import com.technod.learning.dto.LessonResponse;
import com.technod.learning.dto.QuizSubmissionRequest;
import com.technod.learning.dto.QuizSubmissionResponse;
import com.technod.learning.dto.StackLessonCountResponse;
import com.technod.learning.dto.StackProgressResponse;
import com.technod.learning.service.LessonService;
import com.technod.learning.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 학습 목차와 본문, 확인 문제. 스택별 본문 수만 로그인 없이 열려 있다. */
@RestController
public class LessonController {

	private final LessonService lessonService;
	private final QuizService quizService;

	LessonController(LessonService lessonService, QuizService quizService) {
		this.lessonService = lessonService;
		this.quizService = quizService;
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

	@PostMapping("/api/lessons/{slug}/quiz-submissions")
	QuizSubmissionResponse submitQuiz(@LoginMember Long memberId, @PathVariable String slug,
			@Valid @RequestBody QuizSubmissionRequest request) {
		return quizService.submit(memberId, slug, request);
	}

}
