package org.kitabghar.user_service.service;

import java.util.List;

import org.kitabghar.user_service.dto.AuthResponse;
import org.kitabghar.user_service.dto.UpdateUserDto;
import org.kitabghar.user_service.dto.UserDto;
import org.kitabghar.user_service.dto.UserLoginDto;
import org.kitabghar.user_service.enums.UserRole;

public interface IUserService {
	UserDto createUser(UserDto userDto);
	AuthResponse login(UserLoginDto loginDto);
	AuthResponse refreshToken(String refreshToken);
	boolean validateUser(String userNameOrEmail, String password);
	void updateUser(Long userId, UserDto userdto);
	UserDto updateUserProfile(Long userId, UpdateUserDto updateUserDto);
	UserDto updateUserRole(Long userId, UserRole role);
	void markEmailVerified(Long userId);
	void deleteUser(Long userId);
	UserDto getUser(Long userId);
	List<UserDto> getAllUser();
}
