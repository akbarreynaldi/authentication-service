package com.taskmanagement.authenticationservice.helpers;

import org.springframework.stereotype.Component;

@Component
public class AppUtility {
	public boolean isStringNullOrEmpty(String str) {
		return str == null || str.isBlank();
	}
}
