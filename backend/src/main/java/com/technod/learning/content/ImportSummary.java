package com.technod.learning.content;

/** 콘텐츠를 반영한 결과. 숨겼다가 되살린 글은 {@code updated}에 센다. */
public record ImportSummary(int created, int updated, int unchanged, int hidden) {
}
