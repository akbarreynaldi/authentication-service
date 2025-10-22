package com.taskmanagement.authenticationservice.configs.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanagement.authenticationservice.models.dto.GeneralResponseDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AuthEntryPointImpl implements AuthenticationEntryPoint {

	private final Logger log = LoggerFactory.getLogger(AuthEntryPointImpl.class);
	private final ObjectMapper objectMapper;

	public AuthEntryPointImpl(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
		log.error("Authentication Failed: {}", authException.getMessage());
		final String message = authException.getMessage();

		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

		GeneralResponseDTO<?> generalResponseDTO = new GeneralResponseDTO<>().errorResponse(message);
		objectMapper.writeValue(response.getOutputStream(), generalResponseDTO);
	}
}
