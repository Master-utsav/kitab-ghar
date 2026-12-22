package org.kitabghar.user_service.repository;

import org.kitabghar.user_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
		User findByUserName(String userName);
		User findByUserNameOrEmail(String userName, String email);
}
