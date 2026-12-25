package com.technod.learning.service;

import java.util.List;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.learning.domain.Lesson;
import com.technod.learning.domain.LessonProgress;
import com.technod.learning.domain.LessonType;
import com.technod.learning.domain.QuizResult;
import com.technod.learning.dto.QuizSubmissionRequest;
import com.technod.learning.dto.QuizSubmissionResponse;
import com.technod.learning.repository.LessonProgressRepository;
import com.technod.learning.repository.LessonRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

/** 확인 문제 제출과 완료 처리. 정답 판단은 도메인({@link Lesson#grade})이 한다. */
@Service
public class QuizService {

	private final LessonRepository lessonRepository;
	private final LessonProgressRepository progressRepository;

	public QuizService(LessonRepository lessonRepository, LessonProgressRepository progressRepository) {
		this.lessonRepository = lessonRepository;
		this.progressRepository = progressRepository;
	}

	/**
	 * 답을 채점하고, 모두 맞혔으면 본문을 완료로 저장한다. 한번 완료하면 다시 틀려도 그대로 둔다.
	 *
	 * <p>일부러 {@code @Transactional}을 붙이지 않는다. 같은 제출이 동시에 와서 유일 제약에 걸렸을 때
	 * 한 트랜잭션이면 예외를 잡아도 롤백되기 때문이다.
	 */
	public QuizSubmissionResponse submit(Long memberId, String slug, QuizSubmissionRequest request) {
		Lesson lesson = lessonRepository.findWithQuizzesBySlugAndTypeAndActiveTrue(slug, LessonType.MAIN)
				.orElseThrow(() -> new BusinessException(ErrorCode.LESSON_NOT_FOUND));
		List<QuizResult> results = lesson.grade(request.answers());
		boolean completed = isCompleted(memberId, lesson);
		if (!completed && results.stream().allMatch(QuizResult::correct)) {
			complete(memberId, lesson);
			completed = true;
		}
		return QuizSubmissionResponse.of(results, completed);
	}

	private void complete(Long memberId, Lesson lesson) {
		try {
			progressRepository.save(LessonProgress.complete(memberId, lesson));
		} catch (DataIntegrityViolationException e) {
			// 동시에 온 다른 제출이 먼저 저장했으면 이미 완료된 것이다
			if (!isCompleted(memberId, lesson)) {
				throw e;
			}
		}
	}

	private boolean isCompleted(Long memberId, Lesson lesson) {
		return progressRepository.existsByMemberIdAndLessonId(memberId, lesson.getId());
	}

}
