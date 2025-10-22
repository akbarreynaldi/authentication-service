package com.taskmanagement.authenticationservice.services;

import com.taskmanagement.authenticationservice.configs.variable.AppConstants;
import com.taskmanagement.authenticationservice.exceptions.CommonException;
import com.taskmanagement.authenticationservice.exceptions.RoleNotFoundException;
import com.taskmanagement.authenticationservice.models.dto.AuthRequestDTO;
import com.taskmanagement.authenticationservice.models.dto.UserBulkRequestDTO;
import com.taskmanagement.authenticationservice.models.dto.UserRequestDTO;
import com.taskmanagement.authenticationservice.models.dto.UserResponseDTO;
import com.taskmanagement.authenticationservice.models.entity.MRoleEntity;
import com.taskmanagement.authenticationservice.models.entity.UserEntity;
import com.taskmanagement.authenticationservice.repositories.RoleRepository;
import com.taskmanagement.authenticationservice.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for user operations.
 */
@Service
public class UserService implements UserDetailsService {
	private final Logger log = LoggerFactory.getLogger(UserService.class);

	private final PasswordEncoder passwordEncoder;
	private final RoleRepository roleRepository;
	private final UserRepository userRepository;

	public UserService(PasswordEncoder passwordEncoder,
	                   RoleRepository roleRepository,
	                   UserRepository userRepository) {
		this.passwordEncoder = passwordEncoder;
		this.roleRepository = roleRepository;
		this.userRepository = userRepository;
	}

	@Override
	public UserEntity loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<UserEntity> user = userRepository.findByUsername(username);
		return user.orElseThrow(() -> new UsernameNotFoundException(AppConstants.USER_NOT_FOUND));
	}

	public Boolean existsByUsername(String username) {
		return userRepository.findByUsername(username).isPresent();
	}

	public UserResponseDTO createUser(UserRequestDTO request) {
		UserResponseDTO response;
		MRoleEntity role = roleRepository.findByRoleName(request.getRoleName())
			.orElseThrow(() -> new RoleNotFoundException(AppConstants.ROLE_NOT_FOUND));

		try {
			UserEntity user = new UserEntity()
				.setUsername(request.getUsername())
				.setFullName(request.getFullName())
				.setDob(request.getDob())
				.setAddress(request.getAddress())
				.setRole(role)
				.setPasswordHash(passwordEncoder.encode(request.getPassword()))
				.setConfirmationToken(UUID.randomUUID().toString());

			userRepository.save(user);

			response = new UserResponseDTO()
				.setUsername(user.getUsername())
				.setFullName(user.getFullName())
				.setRoleName(user.getRole().getRoleName())
				.setDob(user.getDob())
				.setAddress(user.getAddress());
		} catch (Exception e) {
			log.error("Failed to create user cause: {}", e.getMessage(), e);
			throw new CommonException("Failed to create user", e);
		}

		return response;
	}

	public UserResponseDTO getUserByUsername(String username) {
		UserEntity user = userRepository.findByUsername(username).
			orElseThrow(() -> new UsernameNotFoundException(AppConstants.USER_NOT_FOUND));

		return new UserResponseDTO()
			.setUsername(user.getUsername())
			.setFullName(user.getFullName())
			.setRoleName(user.getRole().getRoleName())
			.setDob(user.getDob())
			.setAddress(user.getAddress());
	}

	public List<UserResponseDTO> getListUser(UserBulkRequestDTO userList) {
		List<UserResponseDTO> response;

		try {
			List<UserEntity> users;
			if (userList != null && !userList.getUsers().isEmpty()) {
				users = userRepository.findAllByUsername(userList.getUsers());
			} else {
				users = userRepository.findAll();
			}

			response = users.stream()
				.map(user -> new UserResponseDTO()
					.setUsername(user.getUsername())
					.setFullName(user.getFullName())
					.setRoleName(user.getRole().getRoleName())
					.setDob(user.getDob())
					.setAddress(user.getAddress()))
				.toList();
		} catch (Exception e) {
			log.error("Failed to get list user cause: {}", e.getMessage(), e);
			throw new CommonException("Failed to get list user", e);
		}

		return response;
	}

	public UserResponseDTO getConfirmationToken(String username) {
		String confirmationToken = userRepository.getConfirmationToken(username)
			.orElseThrow(() -> new UsernameNotFoundException(AppConstants.USER_NOT_FOUND));

		return new UserResponseDTO().setConfirmationToken(confirmationToken);
	}

	public UserResponseDTO updateUser(UserRequestDTO request) {
		MRoleEntity role = roleRepository.findByRoleName(request.getRoleName())
			.orElseThrow(() -> new RoleNotFoundException(AppConstants.ROLE_NOT_FOUND));
		UserEntity user = userRepository.findByUsername(request.getUsername())
			.orElseThrow(() -> new UsernameNotFoundException(AppConstants.USER_NOT_FOUND));

		try {
			user.setUsername(request.getUsername());
			user.setConfirmationToken(String.valueOf(UUID.randomUUID()));
			user.setRole(role);

			userRepository.save(user);
		} catch (Exception e) {
			log.error("Failed to update user cause: {}", e.getMessage(), e);
			throw new CommonException("Failed to update user", e);
		}

		return new UserResponseDTO()
			.setUsername(user.getUsername())
			.setFullName(user.getFullName())
			.setRoleName(user.getRole().getRoleName())
			.setDob(user.getDob())
			.setAddress(user.getAddress());
	}

	public void updatePassword(UserRequestDTO request) {
		UserEntity user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new UsernameNotFoundException(AppConstants.USER_NOT_FOUND));

		try {
			userRepository.updatePassword(user.getUsername(), passwordEncoder.encode(request.getPassword()), String.valueOf(UUID.randomUUID()));
		} catch (Exception e) {
			log.error("Failed to update password cause: {}", e.getMessage(), e);
			throw new CommonException("Failed to update password", e);
		}
	}

	public void updateLoginAttempt(AuthRequestDTO request) {
		try {
			UserEntity user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new UsernameNotFoundException(AppConstants.USER_NOT_FOUND));
			if (user.getLoginAttempt().equals(3)) {
				userRepository.lockedAccount(user.getUsername());
			} else {
				userRepository.updateFailedAttempt(request.getUsername());
			}
		} catch (Exception e) {
			log.error("Failed to update login attempt cause: {}", e.getMessage(), e);
			throw new CommonException("Failed to update login attempt", e);
		}
	}

	public void resetLoginAttempt(AuthRequestDTO request) {
		try {
			userRepository.resetLoginAttempt(request.getUsername());
		} catch (Exception e) {
			log.error("Failed to reset login attempt cause: {}", e.getMessage(), e);
			throw new CommonException("Failed to reset login attempt", e);
		}
	}
}
