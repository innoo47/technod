package com.technod.global.security;

/**
 * 발급한 access token과 남은 유효 시간(초).
 */
public record AccessToken(String value, long expiresIn) {
}
