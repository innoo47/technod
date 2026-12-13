package com.technod.global.error;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 모든 오류 응답의 형식 {@code { code, message }}. 입력 검증 오류만 {@code errors}에 필드별 사유를 담는다.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(String code, String message, List<FieldErrorDetail> errors) {

	public static ErrorResponse of(ErrorCode errorCode) {
		return new ErrorResponse(errorCode.name(), errorCode.message(), null);
	}

	public static ErrorResponse of(ErrorCode errorCode, List<FieldErrorDetail> errors) {
		return new ErrorResponse(errorCode.name(), errorCode.message(), errors);
	}

	/** 입력 검증에 실패한 필드와 사유. */
	public record FieldErrorDetail(String field, String reason) {
	}

}
