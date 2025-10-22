package com.taskmanagement.authenticationservice.services;

import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
import lombok.NonNull;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuditorAwareService implements AuditorAware<String> {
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
