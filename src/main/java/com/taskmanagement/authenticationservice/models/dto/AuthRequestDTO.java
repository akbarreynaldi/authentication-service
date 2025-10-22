package com.taskmanagement.authenticationservice.models.dto;

import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class AuthRequestDTO {
	@NotBlank(message = AppConstants.USERNAME_CANT_BE_EMPTY, groups = {UserRequestDTO.OnRegister.class, UserRequestDTO.OnUpdateUser.class, UserRequestDTO.OnUpdatePassword.class})
	private String username;
	@NotBlank(message = AppConstants.PASSWORD_CANT_BE_EMPTY, groups = {UserRequestDTO.OnRegister.class, UserRequestDTO.OnUpdatePassword.class})
	private String password;

	@Override
	public String toString() {
		return "{" +
			"\"username\": \"" + username + "\"," +
			"\"password\": \"" + password +
			'}';
	}
}
