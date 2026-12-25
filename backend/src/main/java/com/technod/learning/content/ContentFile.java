package com.technod.learning.content;

/** 콘텐츠 파일 하나. {@code path}는 {@code java/synchronized.md}처럼 폴더와 파일 이름이다. */
public record ContentFile(String path, String raw) {
}
