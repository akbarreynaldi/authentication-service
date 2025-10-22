package com.taskmanagement.authenticationservice.models.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class UserRequestDTO {
	@NotBlank(message = AppConstants.USERNAME_CANT_BE_EMPTY, groups = {OnRegister.class, OnUpdateUser.class, OnUpdatePassword.class})
	private String username;
	@NotBlank(message = AppConstants.PASSWORD_CANT_BE_EMPTY, groups = {OnRegister.class, OnUpdatePassword.class})
	private String password;
	@NotBlank(message = AppConstants.CONFIRMATION_PASSWORD_CANT_BE_EMPTY, groups = {OnRegister.class, OnUpdatePassword.class})
	private String confirmPassword;
	@NotBlank(message = AppConstants.ROLE_CANT_BE_EMPTY, groups = {OnRegister.class, OnUpdateUser.class})
	private String roleName;
	@NotBlank(message = AppConstants.FULL_NAME_CANT_BE_EMPTY, groups = {OnRegister.class, OnUpdateUser.class})
	private String fullName;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
	@NotNull(message = AppConstants.DOB_CANT_BE_NULL, groups = {OnRegister.class, OnUpdateUser.class})
	@Past(message = AppConstants.DOB_MUST_BE_IN_THE_PAST, groups = {OnRegister.class, OnUpdateUser.class})
	@Schema(type = "string", pattern = "dd/MM/yyyy", example = "05/03/1998")
	private LocalDate dob;
	@NotBlank(message = AppConstants.ADDRESS_CANT_BE_EMPTY, groups = {OnRegister.class, OnUpdateUser.class})
	private String address;

	@Override
	public String toString() {
		return "{" +
			"\"username\": \"" + username + "\"," +
			"\"password\": \"" + password + "\"," +
			"\"confirmPassword\": \"" + confirmPassword + "\"," +
			"\"roleName\": \"" + roleName + "\"," +
			"\"fullName\": \"" + fullName + "\"," +
			"\"dob\": \"" + dob + "\"," +
			"\"address\": \"" + address +
			'}';
	}

	public interface OnRegister {
	}

	public interface OnUpdateUser {
	}

	public interface OnUpdatePassword {
	}
}
