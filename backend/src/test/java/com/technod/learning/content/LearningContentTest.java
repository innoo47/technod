package com.technod.learning.content;

import static org.assertj.core.api.Assertions.assertThat;

import com.technod.learning.domain.Lesson;
import com.technod.learning.repository.LessonRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

/** 초기 데이터가 있는 DB로 서버를 켜서 콘텐츠를 반영해 본다. 잘못된 콘텐츠는 여기서 빌드가 실패한다. */
class LearningContentTest {

	@Nested
	@SpringBootTest
	@TestPropertySource(properties = {
			"spring.datasource.url=jdbc:h2:mem:learning-content;MODE=MySQL;DATABASE_TO_LOWER=TRUE",
			"spring.sql.init.mode=always", "technod.learning.import-on-startup=true"})
	class 실제_콘텐츠 {

		@Autowired
		ContentSource source;
		@Autowired
		LessonRepository lessonRepository;

		@Test
		void 오류_없이_모두_반영된다() {
			assertThat(lessonRepository.findAllByActiveTrue()).hasSameSizeAs(source.readAll());
		}

	}

	@Nested
	@SpringBootTest
	@TestPropertySource(properties = {
			"spring.datasource.url=jdbc:h2:mem:learning-sample;MODE=MySQL;DATABASE_TO_LOWER=TRUE",
			"spring.sql.init.mode=always", "technod.learning.import-on-startup=true",
			"technod.learning.content-location=classpath*:content-test/*/*.md"})
	class 예시_콘텐츠 {

		@Autowired
		LessonRepository lessonRepository;

		@Test
		void 서버가_켜질_때_반영된다() {
			assertThat(lessonRepository.findAllByActiveTrue()).extracting(Lesson::getSlug)
					.containsExactlyInAnyOrder("synchronized", "thread");
		}

	}

}
