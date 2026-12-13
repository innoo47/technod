package com.technod.global.error;

import java.util.List;

import jakarta.servlet.ServletException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 컨트롤러 밖으로 나온 예외를 {@link ErrorResponse}로 바꾼다(책임 연쇄의 마지막 단계). */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BusinessException.class)
	ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
		return toResponse(e.errorCode(), ErrorResponse.of(e.errorCode()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<ErrorResponse> handleInvalidArgument(MethodArgumentNotValidException e) {
		List<ErrorResponse.FieldErrorDetail> errors = e.getBindingResult().getFieldErrors().stream()
				.map(error -> new ErrorResponse.FieldErrorDetail(error.getField(), error.getDefaultMessage()))
				.toList();
		return toResponse(ErrorCode.INVALID_INPUT, ErrorResponse.of(ErrorCode.INVALID_INPUT, errors));
	}

	/** 본문이 JSON이 아니거나, 경로·쿼리 값의 타입이 맞지 않을 때(예: 숫자 자리에 문자). */
	@ExceptionHandler({HttpMessageNotReadableException.class, TypeMismatchException.class})
	ResponseEntity<ErrorResponse> handleUnreadable(Exception e) {
		return toResponse(ErrorCode.INVALID_INPUT, ErrorResponse.of(ErrorCode.INVALID_INPUT));
	}

	/** 없는 주소, 지원하지 않는 메서드 같은 Spring MVC 예외. 상태 코드에 맞는 {@link ErrorCode}로 바꾼다. */
	@ExceptionHandler({ServletException.class, ErrorResponseException.class})
	ResponseEntity<ErrorResponse> handleSpringWeb(Exception e) {
		if (!(e instanceof org.springframework.web.ErrorResponse springError)) {
			return handleUnexpected(e);
		}
		int status = springError.getStatusCode().value();
		ErrorCode errorCode = switch (status) {
			case 404 -> ErrorCode.NOT_FOUND;
			case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
			default -> status < 500 ? ErrorCode.INVALID_INPUT : ErrorCode.INTERNAL_ERROR;
		};
		return toResponse(errorCode, ErrorResponse.of(errorCode));
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
		log.error("처리하지 못한 예외", e);
		return toResponse(ErrorCode.INTERNAL_ERROR, ErrorResponse.of(ErrorCode.INTERNAL_ERROR));
	}

	private ResponseEntity<ErrorResponse> toResponse(ErrorCode errorCode, ErrorResponse body) {
		return ResponseEntity.status(errorCode.status()).body(body);
	}

}
