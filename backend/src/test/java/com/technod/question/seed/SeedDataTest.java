package com.technod.question.seed;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.technod.global.config.JpaConfig;
import com.technod.global.config.TimeConfig;
import com.technod.question.domain.Question;
import com.technod.question.repository.QuestionRepository;
import com.technod.question.repository.StackQuestionCount;
import com.technod.question.repository.StackRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlConfig;

/** 초기 데이터 SQL이 MySQL 모드 H2에서 실행되고, 채점 기준이 정해진 형식을 지키는지 확인한다. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({JpaConfig.class, TimeConfig.class})
@Sql(scripts = {"classpath:db/seed/00-stack.sql", "classpath:db/seed/01-java.sql", "classpath:db/seed/02-db.sql",
		"classpath:db/seed/03-spring-boot.sql", "classpath:db/seed/04-cs.sql", "classpath:db/seed/05-oop.sql"},
		config = @SqlConfig(encoding = "UTF-8"))
class SeedDataTest {

	@Autowired
	StackRepository stackRepository;
	@Autowired
	QuestionRepository questionRepository;

	@Test
	void 스택은_화면_순서대로_8개다() {
		assertThat(stackRepository.findAllWithActiveQuestionCount())
				.extracting(StackQuestionCount::name)
				.containsExactly("Java", "DB", "Spring Boot", "CS", "OOP", "HTML·CSS", "JavaScript", "React");
	}

	@Test
	void 질문을_쓴_스택은_20개이고_나머지는_아직_없다() {
		assertThat(stackRepository.findAllWithActiveQuestionCount())
				.extracting(StackQuestionCount::questionCount)
				.containsExactly(20L, 20L, 20L, 20L, 20L, 0L, 0L, 0L);
	}

	@Test
	void 질문_코드는_스택_이름과_번호다() {
		List<String> expected = Stream.of("java", "db", "spring-boot", "cs", "oop")
				.flatMap(stack -> IntStream.rangeClosed(1, 20).mapToObj(number -> "%s-%02d".formatted(stack, number)))
				.toList();

		assertThat(questionRepository.findAll()).extracting(Question::getCode)
				.containsExactlyInAnyOrderElementsOf(expected);
	}

	@Test
	void 질문_내용은_겹치지_않는다() {
		assertThat(questionRepository.findAll()).extracting(Question::getContent).doesNotHaveDuplicates();
	}

	@Test
	void 채점_기준은_형식을_지키고_필수_포인트가_3개에서_5개다() {
		assertThat(questionRepository.findAll()).isNotEmpty().allSatisfy(question -> {
			String criteria = question.getGradingCriteria();
			assertThat(criteria).startsWith("[필수 포인트]\n")
					.containsSubsequence("\n\n[가점 포인트]\n- ", "\n\n[흔한 오답]\n- ");
			List<String> required = criteria.substring(0, criteria.indexOf("\n\n[가점 포인트]")).lines().skip(1).toList();
			assertThat(required).hasSizeBetween(3, 5).allMatch(line -> line.matches("\\d\\. .+"));
		});
	}

	@Test
	void 모범_답안은_1분_안팎으로_말할_분량이다() {
		assertThat(questionRepository.findAll()).allSatisfy(question ->
				assertThat(question.getModelAnswer()).as(question.getContent()).hasSizeBetween(300, 600));
	}

}
