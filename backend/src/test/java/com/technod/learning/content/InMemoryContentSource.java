package com.technod.learning.content;

import java.util.ArrayList;
import java.util.List;

/** 테스트용 콘텐츠 저장소. 파일 대신 메모리의 글을 돌려준다. */
public class InMemoryContentSource implements ContentSource {

	private final List<ContentFile> files = new ArrayList<>();

	/** 같은 경로가 있으면 바꾼다. */
	public InMemoryContentSource put(String path, String raw) {
		remove(path);
		files.add(new ContentFile(path, raw));
		return this;
	}

	public void remove(String path) {
		files.removeIf(file -> file.path().equals(path));
	}

	public void clear() {
		files.clear();
	}

	@Override
	public List<ContentFile> readAll() {
		return List.copyOf(files);
	}

}
