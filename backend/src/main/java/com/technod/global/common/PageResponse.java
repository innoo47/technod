package com.technod.global.common;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Slice;

/** 모든 목록 응답의 형식 {@code { content, page, size, hasNext }}. 전체 개수는 세지 않는다. */
public record PageResponse<T>(List<T> content, int page, int size, boolean hasNext) {

	public static <S, T> PageResponse<T> of(Slice<S> slice, Function<S, T> mapper) {
		return new PageResponse<>(slice.getContent().stream().map(mapper).toList(), slice.getNumber(),
				slice.getSize(), slice.hasNext());
	}

}
