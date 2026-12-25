package com.technod.learning.content;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

import com.technod.learning.domain.LessonType;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.dataformat.yaml.YAMLMapper;

/** 콘텐츠 파일을 front matter(YAML)와 본문(Markdown 원문)으로 나눠 읽는다. 본문은 해석하지 않는다. */
@Component
public class LessonContentParser {

	private static final String OPEN = "---\n";
	private static final String CLOSE = "\n---\n";
	private static final String EXTENSION = ".md";

	/** 잘못 쓴 키를 조용히 무시하지 않도록 모르는 키와 두 번 쓴 키는 오류로 본다. */
	private final YAMLMapper yaml = YAMLMapper.builder()
			.enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	public LessonContent parse(ContentFile file) {
		// 운영체제마다 줄바꿈이 달라도 같은 내용이면 해시가 같아야 한다
		String raw = file.raw().replace("\r\n", "\n");
		int close = raw.indexOf(CLOSE);
		if (!raw.startsWith(OPEN) || close < 0) {
			throw invalid(file, "맨 앞에 ---로 감싼 설정이 있어야 한다");
		}
		FrontMatter matter = readFrontMatter(file, raw.substring(OPEN.length(), Math.max(OPEN.length(), close)));
		return new LessonContent(file.path(), slug(file.path()), hash(raw), matter.stack(), matter.type(),
				matter.unit(), matter.order(), matter.title(), matter.summary(), matter.basics(), matter.questions(),
				matter.quizzes(), raw.substring(close + CLOSE.length()).strip());
	}

	private FrontMatter readFrontMatter(ContentFile file, String text) {
		if (text.isBlank()) {
			throw invalid(file, "설정이 비어 있다");
		}
		try {
			return yaml.readValue(text, FrontMatter.class);
		} catch (JacksonException e) {
			throw invalid(file, "설정을 읽을 수 없다: " + e.getOriginalMessage());
		}
	}

	private static String slug(String path) {
		String name = path.substring(path.lastIndexOf('/') + 1);
		return name.endsWith(EXTENSION) ? name.substring(0, name.length() - EXTENSION.length()) : name;
	}

	private static String hash(String text) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("SHA-256을 쓸 수 없습니다", e);
		}
	}

	private static InvalidContentException invalid(ContentFile file, String reason) {
		return new InvalidContentException(List.of(file.path() + ": " + reason));
	}

	private record FrontMatter(String stack, LessonType type, String unit, Integer order, String title,
			String summary, List<String> basics, List<String> questions, List<QuizContent> quizzes) {
	}

}
