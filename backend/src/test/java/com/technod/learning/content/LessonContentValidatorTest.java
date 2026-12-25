package com.technod.learning.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class LessonContentValidatorTest {

	private static final String BASIC = """
			---
			stack: Java
			type: BASIC
			title: 스레드
			summary: 요약
			---
			기초 본문
			""";
	private static final String QUIZ = """
			  - question: 문제
			    options: [하나, 둘]
			    answer: 2
			    correct: 맞은 이유
			    hint: 힌트
			    basic: thread
			""";
	private static final String MAIN = """
			---
			stack: Java
			type: MAIN
			unit: 스레드
			order: 1
			title: 제목
			summary: 요약
			basics: [thread]
			questions: [java-01]
			quizzes:
			""" + QUIZ + QUIZ + """
			---
			두 [스레드](basic:thread)가 있어요.
			""";

	private final LessonContentParser parser = new LessonContentParser();
	private final LessonContentValidator validator = new LessonContentValidator();

	@Test
	void 올바른_콘텐츠는_오류가_없다() {
		assertThat(validate(file("java/thread.md", BASIC), file("java/main.md", MAIN))).isEmpty();
	}

	static Stream<Arguments> brokenMains() {
		return Stream.of(
				broken("없는 스택", "stack: Java", "stack: Kotlin"),
				broken("빈 제목", "title: 제목", "title: ''"),
				broken("제목 없음", "title: 제목\n", ""),
				broken("긴 제목", "title: 제목", "title: " + "가".repeat(101)),
				broken("긴 요약", "summary: 요약", "summary: " + "가".repeat(201)),
				broken("단원 없음", "unit: 스레드\n", ""),
				broken("긴 단원", "unit: 스레드", "unit: " + "가".repeat(51)),
				broken("순서 없음", "order: 1\n", ""),
				broken("빈 본문", "두 [스레드](basic:thread)가 있어요.\n", "\n"),
				broken("MySQL TEXT보다 긴 본문", "있어요.", "가".repeat(22_000)),
				broken("확인 문제 1개", QUIZ + QUIZ, QUIZ),
				broken("확인 문제 4개", QUIZ + QUIZ, QUIZ.repeat(4)),
				brokenQuiz("보기 1개", "options: [하나, 둘]\n    answer: 2", "options: [하나]\n    answer: 1"),
				brokenQuiz("빈 보기", "[하나, 둘]", "['', 둘]"),
				brokenQuiz("정답 번호 0", "answer: 2", "answer: 0"),
				brokenQuiz("정답 번호가 보기보다 큼", "answer: 2", "answer: 3"),
				brokenQuiz("빈 문제", "question: 문제", "question: ''"),
				brokenQuiz("긴 힌트", "hint: 힌트", "hint: " + "가".repeat(501)),
				brokenQuiz("설명 없음", "    correct: 맞은 이유\n", ""),
				brokenQuiz("추천 기초 없음", "    basic: thread\n", ""),
				brokenQuiz("연결하지 않은 추천 기초", "basic: thread", "basic: heap"),
				broken("연결하지 않은 본문 링크", "(basic:thread)", "(basic:heap)"),
				broken("설명이 붙은 본문 링크", "(basic:thread)", "(basic:heap \"설명\")"),
				broken("빈 확인 문제", QUIZ + QUIZ, QUIZ + QUIZ + "  -\n"),
				broken("폴더와 다른 스택", "stack: Java", "stack: DB"),
				broken("겹치는 기초", "basics: [thread]", "basics: [thread, thread]"),
				broken("겹치는 질문", "[java-01]", "[java-01, java-01]"),
				broken("없는 질문 코드", "java-01", "java-99"));
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("brokenMains")
	void 규칙을_어긴_본문은_파일_이름과_함께_알려_준다(String name, UnaryOperator<String> breaking) {
		String raw = breaking.apply(MAIN);
		assertThat(raw).isNotEqualTo(MAIN);

		assertThat(validate(file("java/thread.md", BASIC), file("java/main.md", raw)))
				.singleElement().asString().startsWith("java/main.md: ");
	}

	@ParameterizedTest
	@MethodSource("mainOnlyFields")
	void 기초에는_본문_전용_항목을_쓸_수_없다(String field) {
		assertThat(validate(file("java/thread.md", BASIC),
				file("java/heap.md", BASIC.replace("title:", field + "\ntitle:"))))
				.singleElement().asString().startsWith("java/heap.md: ");
	}

	static Stream<String> mainOnlyFields() {
		return Stream.of("unit: 스레드", "order: 1", "basics: [thread]", "questions: [java-01]",
				"quizzes:\n" + QUIZ.stripTrailing());
	}

	@ParameterizedTest
	@ValueSource(strings = {"Java_Thread", "summary", "progress", "a--b"})
	void 주소로_쓸_수_없는_파일_이름이면_오류다(String slug) {
		assertThat(validate(file("java/" + slug + ".md", BASIC)))
				.singleElement().asString().startsWith("java/" + slug + ".md: ");
	}

	@Test
	void 폴더가_달라도_파일_이름이_같으면_오류다() {
		assertThat(validate(file("java/thread.md", BASIC), file("cs/thread.md", BASIC.replace("stack: Java", "stack: CS"))))
				.singleElement().asString().startsWith("cs/thread.md: ").contains("java/thread.md");
	}

	@Test
	void 한_스택_안에서_본문_순서가_겹치면_오류다() {
		assertThat(validate(file("java/thread.md", BASIC), file("java/first.md", MAIN), file("java/second.md", MAIN),
				file("db/index.md", MAIN.replace("stack: Java", "stack: DB"))))
				.singleElement().asString().startsWith("java/second.md: ").contains("java/first.md");
	}

	@Test
	void 폴더_이름은_스택_이름을_소문자와_하이픈으로_쓴_것이다() {
		assertThat(validate(file("spring-boot/bean.md", BASIC.replace("stack: Java", "stack: Spring Boot")),
				file("html-css/box.md", BASIC.replace("stack: Java", "stack: HTML·CSS")))).isEmpty();
	}

	@Test
	void 같은_단원의_본문_순서가_떨어져_있으면_오류다() {
		// 순서대로 메모리, 스레드, 메모리면 목차는 단원으로 묶여 다음 본문의 순서와 어긋난다
		assertThat(validate(file("java/thread.md", BASIC), file("java/third.md", main("메모리", 3)),
				file("java/first.md", main("메모리", 1)), file("java/second.md", main("스레드", 2))))
				.singleElement().asString().startsWith("java/third.md: ").contains("메모리");
	}

	@Test
	void 기초로_연결한_글이_없거나_본문이면_오류다() {
		String linksToMain = MAIN.replace("order: 1", "order: 2").replace("thread", "first");

		assertThat(validate(file("java/thread.md", BASIC), file("java/first.md", MAIN),
				file("java/second.md", linksToMain)))
				.singleElement().asString().startsWith("java/second.md: ").contains("first");
		assertThat(validate(file("java/first.md", MAIN)))
				.singleElement().asString().startsWith("java/first.md: ").contains("thread");
	}

	@Test
	void 여러_파일의_오류를_한_번에_알려_준다() {
		assertThat(validate(file("java/thread.md", BASIC.replace("요약", "''")),
				file("java/main.md", MAIN.replace("java-01", "java-99")))).hasSize(2);
	}

	private List<String> validate(ContentFile... files) {
		return validator.validate(Stream.of(files).map(parser::parse).toList(), Set.of("Java", "DB", "CS", "Spring Boot", "HTML·CSS"),
				Set.of("java-01"));
	}

	private static String main(String unit, int order) {
		return MAIN.replace("unit: 스레드", "unit: " + unit).replace("order: 1", "order: " + order);
	}

	private static ContentFile file(String path, String raw) {
		return new ContentFile(path, raw);
	}

	private static Arguments broken(String name, String from, String to) {
		return arguments(name, (UnaryOperator<String>) raw -> raw.replace(from, to));
	}

	/** 첫 번째 확인 문제만 망가뜨린다. */
	private static Arguments brokenQuiz(String name, String from, String to) {
		return broken(name, "quizzes:\n" + QUIZ, "quizzes:\n" + QUIZ.replace(from, to));
	}

}
