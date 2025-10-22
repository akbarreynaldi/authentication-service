package com.taskmanagement.authenticationservice.models.dto;

import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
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
public class GeneralResponseDTO<T> {
	private String code;
	private String status;
	private String message;
	private T data;

	public GeneralResponseDTO<T> successResponse(String message, T data) {
		return new GeneralResponseDTO<T>()
			.setCode(AppConstants.SUCCESS_CODE)
			.setStatus(AppConstants.SUCCESS_STATUS)
			.setMessage(message)
			.setData(data);
	}

	public GeneralResponseDTO<T> errorResponse(String message) {
		return new GeneralResponseDTO<T>()
			.setCode(AppConstants.ERROR_CODE)
			.setStatus(AppConstants.ERROR_STATUS)
			.setMessage(message);
	}

	@Override
	public String toString() {
		return "{" +
			"\"code\": \"" + code + "\"," +
			"\"status\": \"" + status + "\"," +
			"\"message\": \"" + message + "\"," +
			"\"data\": \"" + data +
			'}';
	}
}
