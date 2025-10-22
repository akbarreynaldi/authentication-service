package com.taskmanagement.authenticationservice.configs.security;

import com.taskmanagement.authenticationservice.helpers.AppUtility;
import com.taskmanagement.authenticationservice.models.entity.UserEntity;
import com.taskmanagement.authenticationservice.services.JwtService;
import com.taskmanagement.authenticationservice.services.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

	private final HandlerExceptionResolver handlerExceptionResolver;
	private final JwtService jwtService;
	private final UserService userService;
	private final AppUtility appUtility;

	public JwtAuthenticationFilter(HandlerExceptionResolver handlerExceptionResolver,
	                               JwtService jwtService,
	                               UserService userService,
	                               AppUtility appUtility) {
		this.handlerExceptionResolver = handlerExceptionResolver;
		this.jwtService = jwtService;
		this.userService = userService;
		this.appUtility = appUtility;
	}

	@Override
	protected void doFilterInternal(
		@NonNull HttpServletRequest request,
		@NonNull HttpServletResponse response,
		@NonNull FilterChain filterChain
	) {
		final String authHeader = request.getHeader("Authorization");

		try {
			if (appUtility.isStringNullOrEmpty(authHeader) || !authHeader.startsWith("Bearer ")) {
				filterChain.doFilter(request, response);
				return;
			}

			final String token = authHeader.substring(7);
			final String username = jwtService.extractUsername(token);

			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

			if (!appUtility.isStringNullOrEmpty(username) && authentication == null) {
				UserEntity user = userService.loadUserByUsername(username);

				if (Boolean.TRUE.equals(jwtService.isTokenValid(token, user))) {
					UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
						user,
						null,
						user.getAuthorities()
					);

					authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					SecurityContextHolder.getContext().setAuthentication(authenticationToken);
				}

				filterChain.doFilter(request, response);
			}
		} catch (Exception e) {
			log.error("Error while authenticate user cause: {}", e.getMessage(), e);
			handlerExceptionResolver.resolveException(request, response, null, e);
		}
	}
}
