package com.technod.global.error;

import org.springframework.http.HttpStatus;

/**
 * 오류 코드, HTTP 상태, 화면 문구를 한곳에 둔다(OCP: 새 오류는 항목만 추가한다).
 * 문구는 REST API 설계 문서의 오류 코드 표를 따른다.
 */
public enum ErrorCode {

	INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값을 다시 확인해 주세요."),
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요해요."),
	TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "로그인이 만료됐어요."),
	LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 맞지 않아요."),
	INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "로그인이 만료됐어요. 다시 로그인해 주세요."),
	STACK_NOT_FOUND(HttpStatus.NOT_FOUND, "주제를 찾을 수 없어요."),
	QUESTION_NOT_FOUND(HttpStatus.NOT_FOUND, "질문을 찾을 수 없어요."),
	LESSON_NOT_FOUND(HttpStatus.NOT_FOUND, "학습 내용을 찾을 수 없어요."),
	ATTEMPT_NOT_FOUND(HttpStatus.NOT_FOUND, "풀이 기록을 찾을 수 없어요."),
	NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 주소를 찾을 수 없어요."),
	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식이에요."),
	DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일이에요. 로그인해 주세요."),
	GRADING_FAILED(HttpStatus.SERVICE_UNAVAILABLE, "채점 서버에 연결하지 못했어요. 작성한 답변은 그대로 있으니 다시 제출해 주세요."),
	INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "잠시 후 다시 시도해 주세요.");

	private final HttpStatus status;
	private final String message;

	ErrorCode(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
	}

	public HttpStatus status() {
		return status;
	}

	public String message() {
		return message;
	}

}
