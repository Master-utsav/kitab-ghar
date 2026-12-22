package org.kitabghar.user_service.service;

import java.util.List;

import org.kitabghar.user_service.dto.UserDto;
import org.springframework.stereotype.Service;

@Service
public class UserService implements  IUserService{

	@Override
	public UserDto createUser(UserDto userDto) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean validateUser(String userNameOrEmail, String password) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void updateUser(Long userId, UserDto userdto) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void deleteUser(Long userId) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public UserDto getUser(Long userId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<UserDto> getAllUser() {
		// TODO Auto-generated method stub
		return null;
	}

}
