package com.taskmanagement.authenticationservice.controllers;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
import com.taskmanagement.authenticationservice.models.dto.*;
import com.taskmanagement.authenticationservice.models.entity.UserEntity;
import com.taskmanagement.authenticationservice.services.JwtService;
import com.taskmanagement.authenticationservice.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth API", description = "Operations related to authentication")
public class AuthController {
	private final Logger log = LoggerFactory.getLogger(AuthController.class);

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final PasswordEncoder passwordEncoder;
	private final UserService userService;
	private final ObjectMapper mapper;

	public AuthController(AuthenticationManager authenticationManager,
	                      JwtService jwtService,
	                      PasswordEncoder passwordEncoder,
	                      UserService userService) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.passwordEncoder = passwordEncoder;
		this.userService = userService;
		this.mapper = new ObjectMapper();
		this.mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
	}

	@PostMapping("/signup")
	@Operation(summary = "For register new User")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "201", description = "Success Register User", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "400", description = "Invalid Request", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "409", description = "Username Already Exist", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "500", description = "Internal Error", content = {@Content(mediaType = "application/json")})
	})
	public ResponseEntity<GeneralResponseDTO<UserResponseDTO>> register(@Validated(UserRequestDTO.OnRegister.class) @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "User details", required = true) @RequestBody UserRequestDTO request) throws JsonProcessingException {
		GeneralResponseDTO<UserResponseDTO> response = new GeneralResponseDTO<>();

		log.info("Incoming request to register User: {}", request);

		try {
			log.info("Check is username is already in use");
			Boolean existUser = userService.existsByUsername(request.getUsername());
			if (Boolean.TRUE.equals(existUser)) {
				log.error("Error registering user cause: {}", AppConstants.USER_ALREADY_EXISTS);
				return new ResponseEntity<>(response.errorResponse(AppConstants.USER_ALREADY_EXISTS), HttpStatus.CONFLICT);
			}

			if (!request.getPassword().equals(request.getConfirmPassword())) {
				return new ResponseEntity<>(response.errorResponse(AppConstants.PASSWORD_AND_CONFIRMATION_PASSWORD_NOT_MATCH), HttpStatus.BAD_REQUEST);
			}

			log.info("Register user to database");
			UserResponseDTO user = userService.createUser(request);

			return new ResponseEntity<>(response.successResponse(AppConstants.SUCCESS_MESSAGE, user), HttpStatus.CREATED);
		} catch (Exception e) {
			log.error("Error while creating user cause: {}", e.getMessage(), e);
			return new ResponseEntity<>(response.errorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping("/authenticate")
	@Operation(summary = "For Authenticate User")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Success Authenticate User", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "400", description = "Invalid Request", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "401", description = "Username Or Password Invalid", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "500", description = "Internal Error", content = {@Content(mediaType = "application/json")})
	})
	public ResponseEntity<GeneralResponseDTO<AuthResponseDTO>> authenticate(@Validated @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Login details", required = true) @RequestBody AuthRequestDTO request) throws JsonProcessingException {
		GeneralResponseDTO<AuthResponseDTO> response = new GeneralResponseDTO<>();
		log.info("Incoming request to authenticate User: {}", mapper.writeValueAsString(request));

		try {
			log.info("Check user by username to database");
			UserEntity user = userService.loadUserByUsername(request.getUsername());

			log.info("Check is password match");
			if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
				userService.updateLoginAttempt(request);
				log.error(AppConstants.INVALID_USERNAME_PASSWORD);
				return new ResponseEntity<>(response.errorResponse(AppConstants.INVALID_USERNAME_PASSWORD), HttpStatus.UNAUTHORIZED);
			}

			log.info("Authenticate user");
			Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
			);
			SecurityContextHolder.getContext().setAuthentication(authentication);

			log.info("Generate Token");
			String token = jwtService.generateToken(user);
			AuthResponseDTO authResponse = new AuthResponseDTO(user.getUsername(), user.getRole().getRoleName(), token);
			userService.resetLoginAttempt(request);

			return new ResponseEntity<>(response.successResponse(AppConstants.SUCCESS_MESSAGE, authResponse), HttpStatus.OK);
		} catch (Exception e) {
			log.error("Error while authenticating user: {}", e.getMessage(), e);
			return new ResponseEntity<>(response.errorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
