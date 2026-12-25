package com.technod.global.common;

import java.util.List;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** 문자열 목록 ↔ JSON 배열 문자열(어댑터). H2와 MySQL에서 같은 TEXT 컬럼으로 동작한다. */
@Converter
public class StringListConverter implements AttributeConverter<List<String>, String> {

	private static final JsonMapper JSON = JsonMapper.builder().build();
	private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
	};

	@Override
	public String convertToDatabaseColumn(List<String> values) {
		return values == null ? null : JSON.writeValueAsString(values);
	}

	@Override
	public List<String> convertToEntityAttribute(String json) {
		return json == null ? null : JSON.readValue(json, STRING_LIST);
	}

}
