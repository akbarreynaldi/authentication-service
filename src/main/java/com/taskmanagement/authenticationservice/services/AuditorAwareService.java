package com.taskmanagement.authenticationservice.services.impl;

import com.taskmanagement.authenticationservice.config.AppConstants;
import lombok.NonNull;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public class AuditorAwareImpl implements AuditorAware<String> {
	@NonNull
	@Override
	public Optional<String> getCurrentAuditor() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String username = AppConstants.SYSTEM;
		if (authentication != null && authentication.isAuthenticated()) {
			username = SecurityContextHolder.getContext().getAuthentication().getName();
		}
		return Optional.of(username);
	}
}
