package org.kitabghar.user_service.service;

import java.util.List;

import org.kitabghar.user_service.dto.UserDto;

public interface IUserService {
	UserDto createUser(UserDto userDto);
	boolean validateUser(String userNameOrEmail, String password);
	void updateUser(Long userId, UserDto userdto);
	void deleteUser(Long userId);
	UserDto getUser(Long userId);
	List<UserDto> getAllUser();
}
