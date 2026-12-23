package org.kitabghar.user_service.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.kitabghar.user_service.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final long expirationMs;
	private final long refreshExpirationMs;

	public JwtService(
			@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration-ms:86400000}") long expirationMs,
			@Value("${jwt.refresh-expiration-ms:604800000}") long refreshExpirationMs) {
		this.signingKey = buildSigningKey(secret);
		this.expirationMs = expirationMs;
		this.refreshExpirationMs = refreshExpirationMs;
	}

	private SecretKey buildSigningKey(String secret) {
		try {
			byte[] keyBytes = Decoders.BASE64.decode(secret);
			if (keyBytes.length >= 32) {
				return Keys.hmacShaKeyFor(keyBytes);
			}
		} catch (IllegalArgumentException ignored) {
			// Fall back to raw UTF-8 bytes when secret is not Base64-encoded
		}
		byte[] rawBytes = secret.getBytes(StandardCharsets.UTF_8);
		return Keys.hmacShaKeyFor(rawBytes);
	}

	public long getExpirationMs() {
		return expirationMs;
	}

	public String generateAccessToken(User user) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("userId", user.getUserId());
		claims.put("role", user.getRole() != null ? user.getRole().name() : "USER");
		claims.put("type", "ACCESS");
		return buildToken(claims, user.getEmail(), expirationMs);
	}

	public String generateRefreshToken(User user) {
		Map<String, Object> claims = new HashMap<>();
		claims.put("userId", user.getUserId());
		claims.put("type", "REFRESH");
		return buildToken(claims, user.getEmail(), refreshExpirationMs);
	}

	private String buildToken(Map<String, Object> extraClaims, String subject, long ttlMs) {
		long now = System.currentTimeMillis();
		return Jwts.builder()
				.claims(extraClaims)
				.subject(subject)
				.issuedAt(new Date(now))
				.expiration(new Date(now + ttlMs))
				.signWith(signingKey)
				.compact();
	}

	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public String extractTokenType(String token) {
		return extractClaim(token, claims -> claims.get("type", String.class));
	}

	public Long extractUserId(String token) {
		return extractClaim(token, claims -> claims.get("userId", Long.class));
	}

	public String extractRole(String token) {
		return extractClaim(token, claims -> claims.get("role", String.class));
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		try {
			String username = extractUsername(token);
			return username != null
					&& username.equals(userDetails.getUsername())
					&& !isTokenExpired(token);
		} catch (JwtException | IllegalArgumentException ex) {
			return false;
		}
	}

	public boolean isRefreshTokenValid(String token) {
		try {
			String type = extractTokenType(token);
			return "REFRESH".equals(type) && !isTokenExpired(token);
		} catch (JwtException | IllegalArgumentException ex) {
			return false;
		}
	}

	private boolean isTokenExpired(String token) {
		Date expiration = extractClaim(token, Claims::getExpiration);
		return expiration.before(new Date());
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.verifyWith(signingKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
}
