package org.kitabghar.user_service.service;

import java.util.List;
import java.util.Map;

import org.kitabghar.user_service.dao.IUserDao;
import org.kitabghar.user_service.dto.AuthResponse;
import org.kitabghar.user_service.dto.UpdateUserDto;
import org.kitabghar.user_service.dto.UserDto;
import org.kitabghar.user_service.dto.UserLoginDto;
import org.kitabghar.user_service.entity.User;
import org.kitabghar.user_service.enums.AuthProvider;
import org.kitabghar.user_service.enums.UserRole;
import org.kitabghar.user_service.exception.InvalidTokenException;
import org.kitabghar.user_service.exception.ResourceNotFoundException;
import org.kitabghar.user_service.exception.UserAlreadyExistsException;
import org.kitabghar.user_service.security.CustomUserDetails;
import org.kitabghar.user_service.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

@Service
public class UserService implements IUserService {

	private static final Logger log = LoggerFactory.getLogger(UserService.class);

	private final IUserDao userDao;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	private final RestClient restClient;
	private final String mailServiceBaseUrl;

	public UserService(
			IUserDao userDao,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			RestClient.Builder restClientBuilder,
			@Value("${mail.service.base-url:http://localhost:8082}") String mailServiceBaseUrl) {
		this.userDao = userDao;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.restClient = restClientBuilder.build();
		this.mailServiceBaseUrl = mailServiceBaseUrl;
	}

	@Override
	@Transactional
	public UserDto createUser(UserDto userDto) {
		String normalizedEmail = userDto.getEmail().trim().toLowerCase();
		String normalizedUserName = userDto.getUserName().trim();

		if (userDao.existsByEmail(normalizedEmail)) {
			throw new UserAlreadyExistsException("Email is already registered: " + normalizedEmail);
		}
		if (userDao.existsByUserName(normalizedUserName)) {
			throw new UserAlreadyExistsException("Username is already taken: " + normalizedUserName);
		}

		User user = new User();
		user.setUserName(normalizedUserName);
		user.setEmail(normalizedEmail);
		user.setPassword(passwordEncoder.encode(userDto.getPassword()));
		user.setRole(UserRole.USER);
		user.setAuthProvider(AuthProvider.LOCAL);
		user.setIsEmailVerified(false);
		user.setIsDeleted(false);

		User savedUser = userDao.createUser(user);
		sendWelcomeEmailSafely(savedUser);
		return toDto(savedUser);
	}

	@Override
	public AuthResponse login(UserLoginDto loginDto) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						loginDto.getUserNameOrEmail().trim(),
						loginDto.getPassword()
				)
		);

		CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
		User user = userDetails.getUser();

		String accessToken = jwtService.generateAccessToken(user);
		String refreshToken = jwtService.generateRefreshToken(user);
		return new AuthResponse(accessToken, refreshToken, jwtService.getExpirationMs(), toDto(user));
	}

	@Override
	public AuthResponse refreshToken(String refreshToken) {
		if (!jwtService.isRefreshTokenValid(refreshToken)) {
			throw new InvalidTokenException("Invalid or expired refresh token");
		}

		String email = jwtService.extractUsername(refreshToken);
		User user = userDao.findByEmail(email)
				.filter(u -> !Boolean.TRUE.equals(u.getIsDeleted()))
				.orElseThrow(() -> new ResourceNotFoundException("User not found for refresh token"));

		String newAccessToken = jwtService.generateAccessToken(user);
		String newRefreshToken = jwtService.generateRefreshToken(user);
		return new AuthResponse(newAccessToken, newRefreshToken, jwtService.getExpirationMs(), toDto(user));
	}

	@Override
	public boolean validateUser(String userNameOrEmail, String password) {
		if (userNameOrEmail == null || password == null) {
			return false;
		}
		return userDao.findByUserNameOrEmail(userNameOrEmail.trim())
				.filter(user -> !Boolean.TRUE.equals(user.getIsDeleted()))
				.filter(user -> user.getPassword() != null)
				.map(user -> passwordEncoder.matches(password, user.getPassword()))
				.orElse(false);
	}

	@Override
	@Transactional
	public void updateUser(Long userId, UserDto userDto) {
		UpdateUserDto updateDto = new UpdateUserDto();
		updateDto.setUserName(userDto.getUserName());
		updateDto.setEmail(userDto.getEmail());
		updateDto.setPassword(userDto.getPassword());
		updateUserProfile(userId, updateDto);
	}

	@Override
	@Transactional
	public UserDto updateUserProfile(Long userId, UpdateUserDto updateUserDto) {
		User user = findActiveUserOrThrow(userId);

		if (updateUserDto.getUserName() != null && !updateUserDto.getUserName().isBlank()) {
			String newUserName = updateUserDto.getUserName().trim();
			if (!newUserName.equals(user.getUserName()) && userDao.existsByUserName(newUserName)) {
				throw new UserAlreadyExistsException("Username is already taken: " + newUserName);
			}
			user.setUserName(newUserName);
		}

		if (updateUserDto.getEmail() != null && !updateUserDto.getEmail().isBlank()) {
			String newEmail = updateUserDto.getEmail().trim().toLowerCase();
			if (!newEmail.equalsIgnoreCase(user.getEmail()) && userDao.existsByEmail(newEmail)) {
				throw new UserAlreadyExistsException("Email is already registered: " + newEmail);
			}
			user.setEmail(newEmail);
			user.setIsEmailVerified(false);
		}

		if (updateUserDto.getPassword() != null && !updateUserDto.getPassword().isBlank()) {
			user.setPassword(passwordEncoder.encode(updateUserDto.getPassword()));
		}

		userDao.updateUser(userId, user);
		return toDto(user);
	}

	@Override
	@Transactional
	public UserDto updateUserRole(Long userId, UserRole role) {
		User user = findActiveUserOrThrow(userId);
		user.setRole(role);
		userDao.updateUser(userId, user);
		return toDto(user);
	}

	@Override
	@Transactional
	public void markEmailVerified(Long userId) {
		User user = findActiveUserOrThrow(userId);
		user.setIsEmailVerified(true);
		userDao.updateUser(userId, user);
	}

	@Override
	@Transactional
	public void deleteUser(Long userId) {
		findActiveUserOrThrow(userId);
		userDao.deleteUser(userId);
	}

	@Override
	public UserDto getUser(Long userId) {
		return toDto(findActiveUserOrThrow(userId));
	}

	@Override
	public List<UserDto> getAllUser() {
		return userDao.getAllUser().stream()
				.map(this::toDto)
				.toList();
	}

	private User findActiveUserOrThrow(Long userId) {
		User user = userDao.getUser(userId);
		if (user == null) {
			throw new ResourceNotFoundException("User not found with id: " + userId);
		}
		return user;
	}

	private void sendWelcomeEmailSafely(User user) {
		try {
			String url = mailServiceBaseUrl + "/mail/user/welcome";
			Map<String, String> payload = Map.of(
					"to", user.getEmail(),
					"userName", user.getUserName()
			);
			restClient.post()
					.uri(url)
					.contentType(MediaType.APPLICATION_JSON)
					.body(payload)
					.retrieve()
					.toBodilessEntity();
		} catch (Exception ex) {
			log.warn("Failed to send welcome email to {}: {}", user.getEmail(), ex.getMessage());
		}
	}

	private UserDto toDto(User user) {
		return new UserDto(
				user.getUserId(),
				user.getUserName(),
				user.getEmail(),
				user.getRole(),
				user.getAuthProvider(),
				user.getIsEmailVerified(),
				user.getIsDeleted(),
				user.getCreatedAt()
		);
	}
}
