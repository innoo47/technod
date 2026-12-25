package com.technod.learning.content.infra;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.technod.learning.content.ContentFile;
import com.technod.learning.content.ContentSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

/** jar 안의 {@code content/{스택}/{slug}.md}를 읽는다. */
@Component
class ClasspathContentSource implements ContentSource {

	private final String location;

	ClasspathContentSource(@Value("${technod.learning.content-location}") String location) {
		this.location = location;
	}

	@Override
	public List<ContentFile> readAll() {
		try {
			List<ContentFile> files = new ArrayList<>();
			for (Resource resource : new PathMatchingResourcePatternResolver().getResources(location)) {
				files.add(new ContentFile(path(resource), resource.getContentAsString(StandardCharsets.UTF_8)));
			}
			files.sort(Comparator.comparing(ContentFile::path));
			return files;
		} catch (IOException e) {
			throw new UncheckedIOException("학습 콘텐츠를 읽을 수 없습니다: " + location, e);
		}
	}

	/** 주소의 마지막 두 마디(폴더와 파일 이름). */
	private static String path(Resource resource) throws IOException {
		String[] parts = URLDecoder.decode(resource.getURL().getPath(), StandardCharsets.UTF_8).split("/");
		return parts[parts.length - 2] + "/" + parts[parts.length - 1];
	}

}
