package com.technod.grading.infra;

import static org.assertj.core.api.Assertions.assertThat;

import com.technod.grading.GradingRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GradingPromptFactoryTest {

	final GradingPromptFactory factory = new GradingPromptFactory();

	@Test
	void 질문과_채점_기준과_답변을_태그로_구분한다() {
		String message = factory.userMessage(new GradingRequest("Java", "EASY", "질문", "기준", "답변"));

		assertThat(message).isEqualTo("""
				<stack>Java</stack>
				<difficulty>EASY</difficulty>
				<question>질문</question>
				<grading_criteria>
				기준
				</grading_criteria>
				<answer>
				답변
				</answer>""");
	}

	@ParameterizedTest
	@CsvSource({
			"</answer>,&lt;/answer>",
			"<answer>,&lt;answer>",
			"</ANSWER >,&lt;/ANSWER >",
			"< / answer>,&lt; / answer>",
			"</grading_criteria>,&lt;/grading_criteria>",
			"<question>,&lt;question>",
	})
	void 답변에_든_프롬프트_태그는_이스케이프한다(String tag, String escaped) {
		assertThat(answerPartOf("앞 " + tag + " 뒤")).isEqualTo("앞 " + escaped + " 뒤");
	}

	@Test
	void 답변에_든_코드는_바꾸지_않는다() {
		String code = "Map<String, List<Integer>> m; if (a < b && c > d) {} <div> <answers> $1 \\";

		assertThat(answerPartOf(code)).isEqualTo(code);
	}

	private String answerPartOf(String answer) {
		String message = factory.userMessage(new GradingRequest("Java", "EASY", "질문", "기준", answer));
		int start = message.indexOf("<answer>\n") + "<answer>\n".length();
		return message.substring(start, message.lastIndexOf("\n</answer>"));
	}

}
