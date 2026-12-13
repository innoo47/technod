package com.technod.question.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.technod.global.error.BusinessException;
import com.technod.global.error.ErrorCode;
import com.technod.question.dto.QuestionResponse;
import com.technod.question.dto.StackResponse;
import com.technod.question.repository.QuestionRepository;
import com.technod.question.repository.StackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 스택과 질문 조회(읽기 전용). 해결할 문제가 없어 따로 패턴을 넣지 않는다. */
@Service
@Transactional(readOnly = true)
public class QuestionService {

	private final StackRepository stackRepository;
	private final QuestionRepository questionRepository;

	public QuestionService(StackRepository stackRepository, QuestionRepository questionRepository) {
		this.stackRepository = stackRepository;
		this.questionRepository = questionRepository;
	}

	public List<StackResponse> findStacks() {
		return stackRepository.findAllWithActiveQuestionCount().stream()
				.map(StackResponse::from)
				.toList();
	}

	/** 스택의 출제 중인 질문을 무작위 순서로 돌려준다. 진행 번호는 프론트가 목록 위치로 계산한다. */
	public List<QuestionResponse> findQuestionsToSolve(Long stackId) {
		if (!stackRepository.existsById(stackId)) {
			throw new BusinessException(ErrorCode.STACK_NOT_FOUND);
		}
		List<QuestionResponse> questions = new ArrayList<>(questionRepository.findAllByStackIdAndActiveTrue(stackId)
				.stream()
				.map(QuestionResponse::from)
				.toList());
		Collections.shuffle(questions);
		return questions;
	}

	/** 출제 중인 질문 하나(다시 풀기). 숨긴 질문은 찾을 수 없는 것으로 본다. */
	public QuestionResponse findQuestion(Long questionId) {
		return questionRepository.findByIdAndActiveTrue(questionId)
				.map(QuestionResponse::from)
				.orElseThrow(() -> new BusinessException(ErrorCode.QUESTION_NOT_FOUND));
	}

}
