package com.taskmanagement.authenticationservice.repositories;

import com.taskmanagement.authenticationservice.models.entity.UserEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
	Optional<UserEntity> findByUsername(String username);

	@Query(nativeQuery = true, value = "SELECT * FROM users WHERE username IN :userList")
	List<UserEntity> findAllByUsername(@Param("userList") List<String> userList);

	@Query(nativeQuery = true, value = "SELECT confirmation_token FROM users WHERE username = :username")
	Optional<String> getConfirmationToken(@Param("username") String username);

	@Transactional
	@Modifying
	@Query(nativeQuery = true, value = "update users set password_hash = :password, confirmation_token = :uuid WHERE username = :username")
	void updatePassword(@Param("username") String username, @Param("password") String password, @Param("token") String token);

	@Transactional
	@Modifying
	@Query(nativeQuery = true, value = "UPDATE users SET login_attempt = 0, locked_account = false WHERE username = :username")
	void resetLoginAttempt(@Param("username") String username);

	@Transactional
	@Modifying
	@Query(nativeQuery = true, value = "UPDATE users SET login_attempt = login_attempt+1 WHERE username = :username")
	void updateFailedAttempt(@Param("username") String username);

	@Transactional
	@Modifying
	@Query(nativeQuery = true, value = "UPDATE users SET locked_account = true WHERE username = :username")
	void lockedAccount(@Param("username") String username);
}
