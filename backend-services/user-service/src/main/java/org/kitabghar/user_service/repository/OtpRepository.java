package org.kitabghar.user_service.repository;

import org.kitabghar.user_service.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long>{
	Otp findByUserId(Long userId);
}
