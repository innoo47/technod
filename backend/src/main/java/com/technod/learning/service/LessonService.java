package com.technod.learning.service;

import java.util.List;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonType;
import com.technod.learning.dto.CurriculumResponse;
import com.technod.learning.dto.LessonResponse;
import com.technod.learning.dto.StackLessonCountResponse;
import com.technod.learning.dto.StackProgressResponse;
import com.technod.learning.repository.LessonProgressRepository;
import com.technod.learning.repository.LessonRepository;
import com.technod.question.domain.Stack;
import com.technod.question.repository.StackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 목차, 본문, 진도 조회(읽기 전용). 확인 문제 제출은 {@code QuizService}가 맡는다(SRP). */
@Service
@Transactional(readOnly = true)
public class LessonService {

	private final StackRepository stackRepository;
	private final LessonRepository lessonRepository;
	private final LessonProgressRepository progressRepository;

	public LessonService(StackRepository stackRepository, LessonRepository lessonRepository,
			LessonProgressRepository progressRepository) {
		this.stackRepository = stackRepository;
		this.lessonRepository = lessonRepository;
		this.progressRepository = progressRepository;
	}

	public List<StackLessonCountResponse> countLessons() {
		return lessonRepository.countMainByStack().stream().map(StackLessonCountResponse::from).toList();
	}

	public List<StackProgressResponse> countCompleted(Long memberId) {
		return progressRepository.countCompletedByStack(memberId).stream().map(StackProgressResponse::from).toList();
	}

	public CurriculumResponse findCurriculum(Long memberId, Long stackId) {
		Stack stack = stackRepository.findById(stackId)
				.orElseThrow(() -> new BusinessException(ErrorCode.STACK_NOT_FOUND));
		return CurriculumResponse.of(stack,
				lessonRepository.findAllByStackIdAndTypeAndActiveTrueOrderByDisplayOrder(stackId, LessonType.MAIN),
				progressRepository.findCompletedLessonIds(memberId, stackId));
	}

	/** 본문 하나. 기초와 숨긴 글은 찾을 수 없는 것으로 본다. */
	public LessonResponse findLesson(Long memberId, String slug) {
		Lesson lesson = lessonRepository.findBySlugAndTypeAndActiveTrue(slug, LessonType.MAIN)
				.orElseThrow(() -> new BusinessException(ErrorCode.LESSON_NOT_FOUND));
		Lesson next = lessonRepository
				.findFirstByStackIdAndTypeAndActiveTrueAndDisplayOrderGreaterThanOrderByDisplayOrder(
						lesson.getStack().getId(), LessonType.MAIN, lesson.getDisplayOrder())
				.orElse(null);
		return LessonResponse.of(lesson, progressRepository.existsByMemberIdAndLessonId(memberId, lesson.getId()),
				next);
	}

}
