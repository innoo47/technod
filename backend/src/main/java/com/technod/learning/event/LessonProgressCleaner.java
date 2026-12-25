package com.technod.learning.event;

import com.technod.learning.repository.LessonProgressRepository;
import com.technod.member.domain.MemberWithdrawnEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 탈퇴한 회원의 학습 진도를 지운다(옵저버). {@code member} 패키지에서 아는 것은 이벤트뿐이다.
 * 탈퇴와 한 트랜잭션이어야 하므로 트랜잭션 없이 이벤트가 오면 예외가 난다.
 */
@Component
public class LessonProgressCleaner {

	private final LessonProgressRepository progressRepository;

	public LessonProgressCleaner(LessonProgressRepository progressRepository) {
		this.progressRepository = progressRepository;
	}

	@EventListener
	@Transactional(propagation = Propagation.MANDATORY)
	public void deleteProgress(MemberWithdrawnEvent event) {
		progressRepository.deleteAllByMemberId(event.memberId());
	}

}
