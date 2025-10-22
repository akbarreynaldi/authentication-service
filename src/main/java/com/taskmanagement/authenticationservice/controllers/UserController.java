package com.taskmanagement.authenticationservice.controllers;

import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
import com.taskmanagement.authenticationservice.models.dto.GeneralResponseDTO;
import com.taskmanagement.authenticationservice.models.dto.UserBulkRequestDTO;
import com.taskmanagement.authenticationservice.models.dto.UserRequestDTO;
import com.taskmanagement.authenticationservice.models.dto.UserResponseDTO;
import com.taskmanagement.authenticationservice.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/user")
@Tag(name = "User API", description = "Operations related to user management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {
	private final Logger log = LoggerFactory.getLogger(UserController.class);

	private final UserService userService;

	public UserController(UserService userService) {
		this.userService = userService;
	}

	@PutMapping("/update")
	@Operation(summary = "Update User Data")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Success Update User", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "400", description = "Invalid Request", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "409", description = "Username Already Exist", content = {@Content(mediaType = "application/json")}),
		@ApiResponse(responseCode = "500", description = "Internal Error", content = {@Content(mediaType = "application/json")})
	})
	public ResponseEntity<GeneralResponseDTO<UserResponseDTO>> update(@Validated(UserRequestDTO.OnUpdateUser.class) @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "User details", required = true) @RequestBody UserRequestDTO request) {
		GeneralResponseDTO<UserResponseDTO> response = new GeneralResponseDTO<>();

		try {
			Boolean existUser = userService.existsByUsername(request.getUsername());
			if (Boolean.TRUE.equals(existUser)) {
				log.error("Error registering user cause: {}", AppConstants.USER_ALREADY_EXISTS);
				return new ResponseEntity<>(response.errorResponse(AppConstants.USER_ALREADY_EXISTS), HttpStatus.CONFLICT);
			}

			UserResponseDTO user = userService.updateUser(request);

			return new ResponseEntity<>(response.successResponse(AppConstants.SUCCESS_MESSAGE, user), HttpStatus.OK);
		} catch (Exception e) {
			log.error("Error while updating user cause: {}", e.getMessage(), e);
			return new ResponseEntity<>(response.errorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}


	@GetMapping("/{username}")
	@Operation(summary = "Get user by username", description = "Retrieve a user using their username")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "User found"),
		@ApiResponse(responseCode = "404", description = "User not found"),
		@ApiResponse(responseCode = "500", description = "Internal Error")
	})
	public ResponseEntity<GeneralResponseDTO<UserResponseDTO>> getUser(@PathVariable String username) {
		GeneralResponseDTO<UserResponseDTO> response = new GeneralResponseDTO<>();

		try {
			UserResponseDTO user = userService.getUserByUsername(username);

			return new ResponseEntity<>(response.successResponse(AppConstants.SUCCESS_MESSAGE, user), HttpStatus.OK);
		} catch (Exception e) {
			log.error("Error while get user cause: {}", e.getMessage(), e);
			return new ResponseEntity<>(response.errorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PostMapping
	@Operation(summary = "Get all user", description = "Retrieve all user data")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "User found"),
		@ApiResponse(responseCode = "404", description = "User not found"),
		@ApiResponse(responseCode = "500", description = "Internal Error")
	})
	public ResponseEntity<GeneralResponseDTO<List<UserResponseDTO>>> getAllUser(@RequestBody(required = false) UserBulkRequestDTO users) {
		GeneralResponseDTO<List<UserResponseDTO>> response = new GeneralResponseDTO<>();

		try {
			List<UserResponseDTO> user = userService.getListUser(users);

			return new ResponseEntity<>(response.successResponse(AppConstants.SUCCESS_MESSAGE, user), HttpStatus.OK);
		} catch (Exception e) {
			log.error("Error while get all user cause: {}", e.getMessage(), e);
			return new ResponseEntity<>(response.errorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("/confirmation-token/{username}")
	@Operation(summary = "Get confirmation token", description = "Retrieving confirmation token for the purpose of validating forgotten password.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Confirmation Token Found"),
		@ApiResponse(responseCode = "500", description = "Internal Error")
	})
	public ResponseEntity<GeneralResponseDTO<UserResponseDTO>> getConfirmationToken(@PathVariable String username) {
		GeneralResponseDTO<UserResponseDTO> response = new GeneralResponseDTO<>();

		try {
			UserResponseDTO confirmationToken = userService.getConfirmationToken(username);

			return new ResponseEntity<>(response.successResponse(AppConstants.SUCCESS_MESSAGE, confirmationToken), HttpStatus.OK);
		} catch (Exception e) {
			log.error("Error while get confirmation token cause: {}", e.getMessage(), e);
			return new ResponseEntity<>(response.errorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@PutMapping("/update-password/{confirmation-token}")
	@Operation(summary = "For Update password")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Success update password"),
		@ApiResponse(responseCode = "500", description = "Internal Error")
	})
	public ResponseEntity<GeneralResponseDTO<UserResponseDTO>> updatePassword(@PathVariable(name = "confirmation-token") String confirmationToken,
	                                                                          @Validated(UserRequestDTO.OnUpdatePassword.class) @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Password data", required = true) @RequestBody UserRequestDTO request) {
		GeneralResponseDTO<UserResponseDTO> response = new GeneralResponseDTO<>();

		try {
			UserResponseDTO confirmationTokenDB = userService.getConfirmationToken(request.getUsername());

			if (confirmationToken == null || confirmationToken.isBlank() || !confirmationTokenDB.getConfirmationToken().equals(confirmationToken)) {
				return new ResponseEntity<>(response.errorResponse(AppConstants.CONFIRMATION_TOKEN_NOT_VALID), HttpStatus.FORBIDDEN);
			}

			userService.updatePassword(request);

			return new ResponseEntity<>(response.successResponse(AppConstants.SUCCESS_MESSAGE, null), HttpStatus.OK);
		} catch (Exception e) {
			log.error("Error while updating password cause: {}", e.getMessage(), e);
			return new ResponseEntity<>(response.errorResponse(e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
