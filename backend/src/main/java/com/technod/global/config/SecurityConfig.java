package com.technod.global.config;

import com.technod.global.security.JwtAuthenticationEntryPoint;
import com.technod.global.security.JwtAuthenticationFilter;
import com.technod.global.security.JwtProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.json.JsonMapper;

/**
 * 인증 설정. 세션 없이 access token(JWT)으로만 인증한다.
 *
 * <p>로그인 없이 열린 API는 회원가입, 로그인, 토큰 재발급, 로그아웃(refresh 쿠키로 처리), 스택 목록,
 * 스택별 학습 본문 수뿐이다.
 * CSRF 보호는 끈다: access token은 헤더로만 보내고, refresh 쿠키는 SameSite=Strict, Path=/api/auth로 제한한다.
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

	/** 서비스는 이 인터페이스에만 의존한다(DIP). 구현체는 BCrypt. */
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http, JwtProvider jwtProvider, JsonMapper jsonMapper) {
		http
				.csrf(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				// H2 콘솔(local 프로필에서만 켜짐)이 iframe을 쓴다
				.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.POST,
								"/api/auth/signup", "/api/auth/login", "/api/auth/reissue", "/api/auth/logout")
						.permitAll()
						.requestMatchers(HttpMethod.GET, "/api/stacks", "/api/lessons/summary").permitAll()
						.requestMatchers("/h2-console/**", "/error").permitAll()
						.anyRequest().authenticated())
				.exceptionHandling(exceptions -> exceptions
						.authenticationEntryPoint(new JwtAuthenticationEntryPoint(jsonMapper)))
				.addFilterBefore(new JwtAuthenticationFilter(jwtProvider), UsernamePasswordAuthenticationFilter.class);
		return http.build();
	}

}
