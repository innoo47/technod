package com.technod.global.error;

/** 규칙 위반을 알리는 예외. {@link GlobalExceptionHandler}가 {@link ErrorCode}에 맞는 응답으로 바꾼다. */
public class BusinessException extends RuntimeException {

	private final ErrorCode errorCode;

	public BusinessException(ErrorCode errorCode) {
		super(errorCode.name());
		this.errorCode = errorCode;
	}

	public ErrorCode errorCode() {
		return errorCode;
	}

}
