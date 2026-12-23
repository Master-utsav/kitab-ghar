package org.kitabghar.user_service.repository;

import java.util.List;
import java.util.Optional;

import org.kitabghar.user_service.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpRepository extends JpaRepository<Otp, Long> {
	Optional<Otp> findTopByUserUserIdOrderByCreatedAtDesc(Long userId);
	List<Otp> findByUserUserIdAndIsOtpExpiredFalse(Long userId);
	List<Otp> findByIsOtpExpiredTrue();

	@Modifying
	void deleteByIsOtpExpiredTrue();
}
