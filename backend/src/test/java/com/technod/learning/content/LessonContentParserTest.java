package com.technod.learning.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import com.technod.learning.domain.LessonType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LessonContentParserTest {

	/** 설계 문서(design/learning-design.md 6절)의 예시. */
	private static final String EXAMPLE = """
			---
			stack: Java
			type: MAIN              # MAIN(본문) 또는 BASIC(기초)
			unit: 스레드             # 기초에는 쓰지 않는다
			order: 14
			title: synchronized와 volatile
			summary: 값이 왜 틀어지고, 두 키워드가 무엇을 막는지 알아봐요.
			basics: [thread, heap-and-stack, count-plus-plus]
			questions: [java-17]    # 관련 면접 질문 코드
			quizzes:
			  - question: volatile만으로 충분한 경우는?
			    options: [여러 스레드가 count++를 할 때, 한쪽만 쓰고 다른 쪽은 읽기만 할 때, 잔액을 확인하고 출금할 때]
			    answer: 2
			    correct: 최신 값을 보는 것으로 충분해요.
			    hint: 여러 단계인 작업은 volatile로 묶을 수 없어요.
			    basic: count-plus-plus
			---
			두 스레드가 [힙](basic:heap-and-stack)에 있는 값을 바꿔요.

			---

			구분선 뒤의 글
			""";

	private final LessonContentParser parser = new LessonContentParser();

	@Test
	void 설계_문서의_예시를_읽는다() {
		LessonContent content = parse(EXAMPLE);

		assertThat(content).usingRecursiveComparison().ignoringFields("hash", "body").isEqualTo(new LessonContent(
				"java/synchronized.md", "synchronized", null, "Java", LessonType.MAIN, "스레드", 14,
				"synchronized와 volatile", "값이 왜 틀어지고, 두 키워드가 무엇을 막는지 알아봐요.",
				List.of("thread", "heap-and-stack", "count-plus-plus"), List.of("java-17"),
				List.of(new QuizContent("volatile만으로 충분한 경우는?",
						List.of("여러 스레드가 count++를 할 때", "한쪽만 쓰고 다른 쪽은 읽기만 할 때", "잔액을 확인하고 출금할 때"), 2,
						"최신 값을 보는 것으로 충분해요.", "여러 단계인 작업은 volatile로 묶을 수 없어요.", "count-plus-plus")),
				null));
		assertThat(content.hash()).matches("[0-9a-f]{64}");
	}

	@Test
	void 본문_안의_구분선은_본문에_남는다() {
		assertThat(parse(EXAMPLE).body()).startsWith("두 스레드가 ").contains("\n---\n").endsWith("구분선 뒤의 글");
	}

	@Test
	void 줄바꿈이_CRLF여도_결과가_같다() {
		assertThat(parse(EXAMPLE.replace("\n", "\r\n"))).isEqualTo(parse(EXAMPLE));
	}

	@Test
	void 내용이_바뀌면_해시도_바뀐다() {
		assertThat(parse(EXAMPLE + "추가").hash()).isNotEqualTo(parse(EXAMPLE).hash());
	}

	@Test
	void 쓰지_않은_목록은_빈_목록이다() {
		LessonContent content = parse("---\nstack: Java\ntype: BASIC\ntitle: 스레드\nsummary: 요약\n---\n본문");

		assertThat(content.basics()).isEmpty();
		assertThat(content.questions()).isEmpty();
		assertThat(content.quizzes()).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"---\nstack: Java\nquizes: []\n---\n본문",
			"---\nstack: Java\ntype: OTHER\n---\n본문",
			"---\nstack: Java\ntitle: 제목\ntitle: 다른 제목\n---\n본문",
			"---\nstack: [Java\n---\n본문",
			"---\n---\n본문",
			"---\nstack: Java\n본문",
			"본문만 있는 파일",
			""})
	void 형식이_틀리면_파일_이름과_함께_알려_준다(String raw) {
		assertThatThrownBy(() -> parse(raw))
				.isInstanceOf(InvalidContentException.class)
				.hasMessageContaining("java/synchronized.md: ");
	}

	private LessonContent parse(String raw) {
		return parser.parse(new ContentFile("java/synchronized.md", raw));
	}

}
