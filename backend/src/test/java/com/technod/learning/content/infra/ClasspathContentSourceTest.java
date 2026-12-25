package com.technod.learning.content.infra;

import static org.assertj.core.api.Assertions.assertThat;

import com.technod.learning.content.ContentFile;
import org.junit.jupiter.api.Test;

class ClasspathContentSourceTest {

	@Test
	void 폴더와_파일_이름을_경로로_하여_모두_읽는다() {
		assertThat(new ClasspathContentSource("classpath*:content-test/*/*.md").readAll())
				.extracting(ContentFile::path).containsExactly("java/synchronized.md", "java/thread.md");
	}

	@Test
	void 한글을_깨뜨리지_않고_읽는다() {
		assertThat(new ClasspathContentSource("classpath*:content-test/java/thread.md").readAll())
				.singleElement().extracting(ContentFile::raw).asString().contains("title: 스레드");
	}

	@Test
	void 맞는_파일이_없으면_빈_목록이다() {
		assertThat(new ClasspathContentSource("classpath*:no-such-folder/*/*.md").readAll()).isEmpty();
	}

}
