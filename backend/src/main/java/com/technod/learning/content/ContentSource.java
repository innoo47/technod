package com.technod.learning.content;

import java.util.List;

/** 콘텐츠 파일을 읽어 오는 곳(전략). 어디에 있는지는 구현체만 안다(DIP). */
public interface ContentSource {

	/** 모든 파일. 없으면 빈 목록이다. */
	List<ContentFile> readAll();

}
