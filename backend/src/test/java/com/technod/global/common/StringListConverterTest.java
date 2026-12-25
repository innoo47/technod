package com.technod.global.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

class StringListConverterTest {

	private final StringListConverter converter = new StringListConverter();

	@Test
	void 목록을_JSON_배열_문자열로_저장한다() {
		assertThat(converter.convertToDatabaseColumn(List.of("하나", "둘"))).isEqualTo("[\"하나\",\"둘\"]");
	}

	@Test
	void 따옴표와_줄바꿈이_있어도_원래_목록으로_되돌린다() {
		List<String> values = List.of("\"put\"은, [안전]하지 않아요.", "첫 줄\n둘째 줄");

		assertThat(converter.convertToEntityAttribute(converter.convertToDatabaseColumn(values))).isEqualTo(values);
	}

	@Test
	void 빈_목록도_빈_목록으로_되돌린다() {
		assertThat(converter.convertToEntityAttribute(converter.convertToDatabaseColumn(List.of()))).isEmpty();
	}

}
