package com.technod.global.security;

import java.io.IOException;
import java.util.List;

import com.technod.global.error.BusinessException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * {@code Authorization: Bearer} 헤더의 access token을 검증해 로그인 회원 ID를 보안 컨텍스트에 넣는다(책임 연쇄).
 *
 * <p>토큰이 없거나 잘못돼도 여기서 응답을 끊지 않는다. 인증이 필요한 요청이면 {@link JwtAuthenticationEntryPoint}가
 * 이 필터가 남긴 오류 코드(만료면 {@code TOKEN_EXPIRED})로 401을 응답한다.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	static final String ERROR_CODE_ATTRIBUTE = JwtAuthenticationFilter.class.getName() + ".errorCode";
	private static final String BEARER_PREFIX = "Bearer ";

	private final JwtProvider jwtProvider;

	public JwtAuthenticationFilter(JwtProvider jwtProvider) {
		this.jwtProvider = jwtProvider;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header != null && header.startsWith(BEARER_PREFIX)) {
			authenticate(request, header.substring(BEARER_PREFIX.length()));
		}
		chain.doFilter(request, response);
	}

	private void authenticate(HttpServletRequest request, String token) {
		try {
			Long memberId = jwtProvider.parseAccessToken(token);
			var authentication = new UsernamePasswordAuthenticationToken(memberId, null, List.of());
			SecurityContextHolder.getContext().setAuthentication(authentication);
		} catch (BusinessException e) {
			request.setAttribute(ERROR_CODE_ATTRIBUTE, e.errorCode());
		}
	}

}
