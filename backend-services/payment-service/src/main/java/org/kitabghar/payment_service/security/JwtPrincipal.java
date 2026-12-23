package org.kitabghar.payment_service.security;

public record JwtPrincipal(Long userId, String email, String role) {
	public boolean isAdmin() {
		return "ADMIN".equalsIgnoreCase(role);
	}
}
