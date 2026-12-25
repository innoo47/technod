package com.technod.learning.content;

import java.util.List;

/** 콘텐츠에 오류가 있어 반영할 수 없다. 서버를 켤 때 나므로 사용자 응답이 아니라 로그로 보인다. */
public class InvalidContentException extends RuntimeException {

	private final List<String> errors;

	public InvalidContentException(List<String> errors) {
		super("학습 콘텐츠에 오류가 있습니다:\n- " + String.join("\n- ", errors));
		this.errors = List.copyOf(errors);
	}

	/** {@code 파일 경로: 이유} 형식의 오류 목록. */
	public List<String> errors() {
		return errors;
	}

}
