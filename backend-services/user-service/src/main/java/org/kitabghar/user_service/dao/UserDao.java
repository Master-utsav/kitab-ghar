package org.kitabghar.user_service.dao;

import java.util.List;

import org.kitabghar.user_service.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserDao implements IUserDao {

	@Override
	public User createUser(User user) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean validateUser(String userNameOrEmail, String password) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void updateUser(Long userId, User user) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void deleteUser(Long userId) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public User getUser(Long userId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<User> getAllUser() {
		// TODO Auto-generated method stub
		return null;
	}



}
