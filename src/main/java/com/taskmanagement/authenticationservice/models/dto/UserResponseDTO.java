package com.taskmanagement.authenticationservice.model.dto;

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
public class UserResponseDTO {
	private String username;

	private String roleName;

	private String fullName;

	private LocalDate dob;

	private String address;

	private String confirmationToken;
}
