package org.kitabghar.user_service.security;

import org.kitabghar.user_service.entity.User;
import org.kitabghar.user_service.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String userNameOrEmail) throws UsernameNotFoundException {
		User user = userRepository.findByUserNameOrEmail(userNameOrEmail, userNameOrEmail)
				.filter(u -> !Boolean.TRUE.equals(u.getIsDeleted()))
				.orElseThrow(() -> new UsernameNotFoundException("User not found with identifier: " + userNameOrEmail));
		return new CustomUserDetails(user);
	}
}
