package com.taskmanagement.authenticationservice.exceptions;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
import com.taskmanagement.authenticationservice.models.dto.GeneralResponseDTO;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.security.sasl.AuthenticationException;
import java.time.LocalDate;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Object> handleException(Exception e) {
		GeneralResponseDTO<?> generalResponseDTO = new GeneralResponseDTO<>().errorResponse(e.getMessage());
		return new ResponseEntity<>(generalResponseDTO, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(exception = {AuthenticationException.class, SignatureException.class, ExpiredJwtException.class})
	public ResponseEntity<Object> handleAuthenticationException(Exception e) {
		GeneralResponseDTO<?> generalResponseDTO = new GeneralResponseDTO<>().errorResponse(e.getMessage());
		return new ResponseEntity<>(generalResponseDTO, HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Object> handleValidationException(MethodArgumentNotValidException ex) {
		BindingResult result = ex.getBindingResult();
		GeneralResponseDTO<?> apiErrorResponse = new GeneralResponseDTO<>();

		StringBuilder errorMessage = new StringBuilder();
		for (FieldError error : result.getFieldErrors()) {
			errorMessage.append(error.getDefaultMessage());
			if (result.getFieldErrors().indexOf(error) < result.getFieldErrors().size() - 1) {
				errorMessage.append(", ");
			}
		}

		return new ResponseEntity<>(apiErrorResponse.errorResponse(errorMessage.toString()), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Object> handleInvalidFormat(HttpMessageNotReadableException ex) {
		Throwable cause = ex.getCause();
		GeneralResponseDTO<?> apiErrorResponse = new GeneralResponseDTO<>();

		if (cause instanceof InvalidFormatException invalidFormatException &&
			invalidFormatException.getTargetType() == LocalDate.class) {
			return new ResponseEntity<>(apiErrorResponse.errorResponse(AppConstants.DOB_MUST_BE_CORRECT_FORMAT), HttpStatus.BAD_REQUEST);
		}

		return new ResponseEntity<>(apiErrorResponse.errorResponse(AppConstants.DATE_MUST_BE_CORRECT_FORMAT), HttpStatus.BAD_REQUEST);
	}
}
