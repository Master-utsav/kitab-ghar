package org.kitabghar.user_service.dao;

import java.util.List;
import java.util.Optional;

import org.kitabghar.user_service.entity.User;

public interface IUserDao {
	User createUser(User user);
	boolean validateUser(String userNameOrEmail, String password);
	void updateUser(Long userId, User user);
	void deleteUser(Long userId);
	User getUser(Long userId);
	List<User> getAllUser();
	Optional<User> findByEmail(String email);
	Optional<User> findByUserNameOrEmail(String userNameOrEmail);
	boolean existsByEmail(String email);
	boolean existsByUserName(String userName);
}
