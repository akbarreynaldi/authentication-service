package com.taskmanagement.authenticationservice.services;

import com.taskmanagement.authenticationservice.models.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class JwtService {
	private final Logger log = LoggerFactory.getLogger(JwtService.class);

	private final String jwtSecretKey;
	private final Long jwtExpirationTime;

	public JwtService(Environment env) {
		this.jwtSecretKey = env.getProperty("security.jwt.secret-key");
		this.jwtExpirationTime = Long.parseLong(Objects.requireNonNull(env.getProperty("security.jwt.expiration-time")));
	}

	public Key getSignKey() {
		byte[] keyBytes = jwtSecretKey.getBytes();
		return Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateToken(UserEntity user) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("authorities", user.getRole().getRoleName());
		claims.put("username", user.getUsername());

		return Jwts
			.builder()
			.setClaims(claims)
			.setSubject(user.getUsername())
			.setIssuedAt(new Date())
			.setExpiration(new Date(System.currentTimeMillis() + jwtExpirationTime))
			.signWith(getSignKey(), SignatureAlgorithm.HS256)
			.compact();
	}

	public Claims extractAllClaims(String token) {
		return Jwts
			.parserBuilder()
			.setSigningKey(getSignKey())
			.build()
			.parseClaimsJws(token)
			.getBody();
	}

	public Date extractExpiration(String token) {
		return extractAllClaims(token).getExpiration();
	}

	public Boolean isTokenValid(String token, UserEntity user) {
		String username = extractAllClaims(token).getSubject();
		return username.equals(user.getUsername());
	}

	public Boolean isTokenExpired(String token) {
		Date expiration = extractExpiration(token);
		return expiration.before(new Date());
	}

	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}
}
