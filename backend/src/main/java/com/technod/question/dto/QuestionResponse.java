package com.technod.question.dto;

import com.technod.question.domain.Difficulty;
import com.technod.question.domain.Question;

/**
 * 출제할 질문. 채점 기준({@code gradingCriteria})과 모범 답안({@code modelAnswer}) 필드는 일부러 두지 않는다(NFR-04, ISP).
 * 필드가 아예 없으므로 실수로 내보낼 수 없다.
 */
public record QuestionResponse(Long id, String content, Difficulty difficulty) {

	public static QuestionResponse from(Question question) {
		return new QuestionResponse(question.getId(), question.getContent(), question.getDifficulty());
	}

}
