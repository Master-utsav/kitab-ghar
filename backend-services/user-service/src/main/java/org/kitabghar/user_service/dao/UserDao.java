package org.kitabghar.user_service.dao;

import java.util.List;
import java.util.Optional;

import org.kitabghar.user_service.entity.User;
import org.kitabghar.user_service.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class UserDao implements IUserDao {

	private final UserRepository userRepository;

	public UserDao(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public User createUser(User user) {
		return userRepository.save(user);
	}

	@Override
	public boolean validateUser(String userNameOrEmail, String password) {
		return userRepository.findByUserNameOrEmail(userNameOrEmail, userNameOrEmail)
				.filter(user -> !Boolean.TRUE.equals(user.getIsDeleted()))
				.map(user -> password != null && password.equals(user.getPassword()))
				.orElse(false);
	}

	@Override
	public void updateUser(Long userId, User user) {
		user.setUserId(userId);
		userRepository.save(user);
	}

	@Override
	public void deleteUser(Long userId) {
		userRepository.findByUserIdAndIsDeletedFalse(userId).ifPresent(user -> {
			user.setIsDeleted(true);
			userRepository.save(user);
		});
	}

	@Override
	public User getUser(Long userId) {
		return userRepository.findByUserIdAndIsDeletedFalse(userId).orElse(null);
	}

	@Override
	public List<User> getAllUser() {
		return userRepository.findByIsDeletedFalse();
	}

	@Override
	public Optional<User> findByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	@Override
	public Optional<User> findByUserNameOrEmail(String userNameOrEmail) {
		return userRepository.findByUserNameOrEmail(userNameOrEmail, userNameOrEmail);
	}

	@Override
	public boolean existsByEmail(String email) {
		return userRepository.existsByEmail(email);
	}

	@Override
	public boolean existsByUserName(String userName) {
		return userRepository.existsByUserName(userName);
	}
}
