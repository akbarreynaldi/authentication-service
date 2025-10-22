package com.taskmanagement.authenticationservice.models.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.ColumnDefault;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Entity
@Table(name = "users")
public class UserEntity extends BaseEntity implements UserDetails {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Long id;

	@Column(name = "username", nullable = false, length = 30)
	private String username;

	@Column(name = "full_name", nullable = false, length = 50)
	private String fullName;

	@Column(name = "dob", nullable = false)
	private LocalDate dob;

	@Column(name = "address", nullable = false, length = 150)
	private String address;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "role_id", nullable = false)
	private MRoleEntity role;

	@Column(name = "password_hash", nullable = false)
	private String passwordHash;

	@Column(name = "confirmation_token", nullable = false, length = Integer.MAX_VALUE)
	private String confirmationToken;

	@ColumnDefault("0")
	@Column(name = "login_attempt", nullable = false)
	private Integer loginAttempt = 0;

	@ColumnDefault("false")
	@Column(name = "locked_account", nullable = false)
	private Boolean lockedAccount = false;

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		GrantedAuthority grantedAuthority = new SimpleGrantedAuthority(role.getRoleName());
		return List.of(grantedAuthority);
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public boolean isAccountNonLocked() {
		return !lockedAccount;
	}
}