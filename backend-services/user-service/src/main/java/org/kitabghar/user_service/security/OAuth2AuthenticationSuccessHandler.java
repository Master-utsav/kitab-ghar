package org.kitabghar.user_service.security;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.kitabghar.user_service.entity.User;
import org.kitabghar.user_service.enums.AuthProvider;
import org.kitabghar.user_service.enums.UserRole;
import org.kitabghar.user_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final String redirectUri;

	public OAuth2AuthenticationSuccessHandler(
			UserRepository userRepository,
			JwtService jwtService,
			@Value("${app.oauth2.redirect-uri:http://localhost:5173/oauth2/callback}") String redirectUri) {
		this.userRepository = userRepository;
		this.jwtService = jwtService;
		this.redirectUri = redirectUri;
	}

	@Override
	public void onAuthenticationSuccess(
			HttpServletRequest request,
			HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {

		OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
		OAuth2User oauthUser = oauthToken.getPrincipal();
		String registrationId = oauthToken.getAuthorizedClientRegistrationId();
		AuthProvider provider = resolveProvider(registrationId);

		String email = extractEmail(oauthUser, provider);
		String displayName = extractDisplayName(oauthUser, email);

		User user = userRepository.findByEmail(email).orElseGet(() -> {
			User newUser = new User();
			newUser.setUserName(displayName);
			newUser.setEmail(email);
			newUser.setPassword(null);
			newUser.setRole(UserRole.USER);
			newUser.setAuthProvider(provider);
			newUser.setIsEmailVerified(true);
			newUser.setIsDeleted(false);
			return userRepository.save(newUser);
		});

		if (Boolean.TRUE.equals(user.getIsDeleted())) {
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			response.setContentType("application/json");
			response.getWriter().write(
					"{\"httpStatus\":\"FORBIDDEN\",\"responseStatus\":\"ERROR\",\"message\":\"Account has been deleted\",\"object\":null}"
			);
			return;
		}

		if (!Boolean.TRUE.equals(user.getIsEmailVerified())) {
			user.setIsEmailVerified(true);
			user = userRepository.save(user);
		}

		String accessToken = jwtService.generateAccessToken(user);
		String refreshToken = jwtService.generateRefreshToken(user);

		String targetUrl = redirectUri
				+ "?accessToken=" + encode(accessToken)
				+ "&refreshToken=" + encode(refreshToken)
				+ "&tokenType=Bearer"
				+ "&expiresIn=" + jwtService.getExpirationMs();

		getRedirectStrategy().sendRedirect(request, response, targetUrl);
	}

	private AuthProvider resolveProvider(String registrationId) {
		if (registrationId == null) {
			return AuthProvider.LOCAL;
		}
		return switch (registrationId.toLowerCase()) {
			case "google" -> AuthProvider.GOOGLE;
			case "github" -> AuthProvider.GITHUB;
			default -> AuthProvider.LOCAL;
		};
	}

	private String extractEmail(OAuth2User oauthUser, AuthProvider provider) {
		Object emailAttr = oauthUser.getAttribute("email");
		if (emailAttr != null && !emailAttr.toString().isBlank()) {
			return emailAttr.toString().trim().toLowerCase();
		}
		Object loginAttr = oauthUser.getAttribute("login");
		if (provider == AuthProvider.GITHUB && loginAttr != null) {
			return loginAttr.toString().trim().toLowerCase() + "@users.noreply.github.com";
		}
		return oauthUser.getName().trim().toLowerCase() + "@oauth.kitabghar.local";
	}

	private String extractDisplayName(OAuth2User oauthUser, String email) {
		Object nameAttr = oauthUser.getAttribute("name");
		if (nameAttr != null && !nameAttr.toString().isBlank()) {
			String name = nameAttr.toString().trim();
			return name.length() > 100 ? name.substring(0, 100) : name;
		}
		Object loginAttr = oauthUser.getAttribute("login");
		if (loginAttr != null && !loginAttr.toString().isBlank()) {
			return loginAttr.toString().trim();
		}
		int atIndex = email.indexOf('@');
		return atIndex > 0 ? email.substring(0, atIndex) : email;
	}

	private String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}
}
