package com.technod.learning.content;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 서버가 켜질 때 콘텐츠를 반영한다. 웹 서버가 요청을 받기 전에 끝나야 하므로 {@code ApplicationRunner}를 쓰지 않는다.
 * 콘텐츠에 오류가 있으면 예외가 나서 서버가 켜지지 않는다.
 */
@Slf4j
@Component
@ConditionalOnProperty("technod.learning.import-on-startup")
class ContentImportOnStartup implements SmartInitializingSingleton {

	private final LessonImporter lessonImporter;

	ContentImportOnStartup(LessonImporter lessonImporter) {
		this.lessonImporter = lessonImporter;
	}

	@Override
	public void afterSingletonsInstantiated() {
		ImportSummary summary = lessonImporter.importAll();
		log.info("학습 콘텐츠 반영: 추가 {}, 수정 {}, 그대로 {}, 숨김 {}", summary.created(), summary.updated(),
				summary.unchanged(), summary.hidden());
	}

}
