package org.kitabghar.payment_service.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private static final String BEARER_PREFIX = "Bearer ";

	private final SecretKey signingKey;

	public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret) {
		this.signingKey = buildSigningKey(secret);
	}

	private SecretKey buildSigningKey(String secret) {
		try {
			byte[] keyBytes = Decoders.BASE64.decode(secret);
			if (keyBytes.length >= 32) {
				return Keys.hmacShaKeyFor(keyBytes);
			}
		} catch (IllegalArgumentException ignored) {
			// Fall back to raw UTF-8 bytes
		}
		return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {

		String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
			filterChain.doFilter(request, response);
			return;
		}

		String jwt = authHeader.substring(BEARER_PREFIX.length()).trim();
		if (jwt.isEmpty()) {
			filterChain.doFilter(request, response);
			return;
		}

		try {
			Claims claims = Jwts.parser()
					.verifyWith(signingKey)
					.build()
					.parseSignedClaims(jwt)
					.getPayload();

			if (!"ACCESS".equals(claims.get("type", String.class))) {
				filterChain.doFilter(request, response);
				return;
			}

			String email = claims.getSubject();
			Number userIdNum = claims.get("userId", Number.class);
			Long userId = userIdNum != null ? userIdNum.longValue() : null;
			String role = claims.get("role", String.class);
			String effectiveRole = (role != null && !role.isBlank()) ? role : "USER";

			if (email != null && userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
				JwtPrincipal principal = new JwtPrincipal(userId, email, effectiveRole);
				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
						principal,
						null,
						List.of(new SimpleGrantedAuthority("ROLE_" + effectiveRole))
				);
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
		} catch (JwtException | IllegalArgumentException ignored) {
			// Invalid/expired token: leave unauthenticated
		}

		filterChain.doFilter(request, response);
	}
}
