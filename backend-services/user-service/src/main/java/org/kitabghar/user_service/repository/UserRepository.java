package org.kitabghar.user_service.repository;

import java.util.List;
import java.util.Optional;

import org.kitabghar.user_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByUserName(String userName);
	Optional<User> findByEmail(String email);
	Optional<User> findByUserNameOrEmail(String userName, String email);
	Optional<User> findByUserIdAndIsDeletedFalse(Long userId);
	List<User> findByIsDeletedFalse();
	boolean existsByEmail(String email);
	boolean existsByUserName(String userName);
}
