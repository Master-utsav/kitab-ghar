package org.kitabghar.user_service.controllers;

import java.util.List;

import org.kitabghar.user_service.dto.ApiResponse;
import org.kitabghar.user_service.dto.AuthResponse;
import org.kitabghar.user_service.dto.RefreshTokenRequest;
import org.kitabghar.user_service.dto.UpdateRoleRequest;
import org.kitabghar.user_service.dto.UpdateUserDto;
import org.kitabghar.user_service.dto.UserDto;
import org.kitabghar.user_service.dto.UserLoginDto;
import org.kitabghar.user_service.enums.ResponseStatus;
import org.kitabghar.user_service.enums.UserRole;
import org.kitabghar.user_service.security.CustomUserDetails;
import org.kitabghar.user_service.service.IUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

	private final IUserService userService;

	public UserController(IUserService userService) {
		this.userService = userService;
	}

	@PostMapping("/auth/signup")
	public ResponseEntity<ApiResponse<UserDto>> userPostMapper(@Valid @RequestBody UserDto userDto) {
		UserDto newUserDto = userService.createUser(userDto);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(HttpStatus.CREATED, ResponseStatus.SUCCESS, "User Created Successfully", newUserDto));
	}

	@PostMapping("/auth/login")
	public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody UserLoginDto loginDto) {
		AuthResponse authResponse = userService.login(loginDto);
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Login successful", authResponse));
	}

	@PostMapping("/auth/refresh")
	public ResponseEntity<ApiResponse<AuthResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
		AuthResponse authResponse = userService.refreshToken(request.getRefreshToken());
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Token refreshed successfully", authResponse));
	}

	@GetMapping("/me")
	public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@AuthenticationPrincipal CustomUserDetails currentUser) {
		UserDto userDto = userService.getUser(currentUser.getUserId());
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Current user fetched successfully", userDto));
	}

	@GetMapping("/{userId}")
	public ResponseEntity<ApiResponse<UserDto>> getUser(
			@PathVariable Long userId,
			@AuthenticationPrincipal CustomUserDetails currentUser) {
		verifyOwnerOrAdmin(userId, currentUser);
		UserDto userDto = userService.getUser(userId);
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "User fetched successfully", userDto));
	}

	@PutMapping("/{userId}")
	public ResponseEntity<ApiResponse<UserDto>> updateUser(
			@PathVariable Long userId,
			@Valid @RequestBody UpdateUserDto updateUserDto,
			@AuthenticationPrincipal CustomUserDetails currentUser) {
		verifyOwnerOrAdmin(userId, currentUser);
		UserDto updated = userService.updateUserProfile(userId, updateUserDto);
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "User updated successfully", updated));
	}

	@DeleteMapping("/{userId}")
	public ResponseEntity<ApiResponse<Void>> deleteUser(
			@PathVariable Long userId,
			@AuthenticationPrincipal CustomUserDetails currentUser) {
		verifyOwnerOrAdmin(userId, currentUser);
		userService.deleteUser(userId);
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "User deleted successfully", null));
	}

	@GetMapping("/admin/all")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
		List<UserDto> users = userService.getAllUser();
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "Users fetched successfully", users));
	}

	@PatchMapping("/admin/{userId}/role")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<UserDto>> updateUserRole(
			@PathVariable Long userId,
			@Valid @RequestBody UpdateRoleRequest request) {
		UserDto updated = userService.updateUserRole(userId, request.getRole());
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(HttpStatus.OK, ResponseStatus.SUCCESS, "User role updated successfully", updated));
	}

	private void verifyOwnerOrAdmin(Long targetUserId, CustomUserDetails currentUser) {
		if (currentUser == null) {
			throw new AccessDeniedException("Authentication required");
		}
		boolean isOwner = currentUser.getUserId().equals(targetUserId);
		boolean isAdmin = currentUser.getRole() == UserRole.ADMIN;
		if (!isOwner && !isAdmin) {
			throw new AccessDeniedException("You are not authorized to access this user resource");
		}
	}
}
