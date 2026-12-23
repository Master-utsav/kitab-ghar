package org.kitabghar.user_service.dao;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

import org.kitabghar.user_service.entity.Otp;
import org.kitabghar.user_service.entity.User;
import org.kitabghar.user_service.exception.ResourceNotFoundException;
import org.kitabghar.user_service.repository.OtpRepository;
import org.kitabghar.user_service.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OtpDao implements IOtpDao {

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();
	private static final int OTP_EXPIRY_MINUTES = 10;

	private final OtpRepository otpRepository;
	private final UserRepository userRepository;

	public OtpDao(OtpRepository otpRepository, UserRepository userRepository) {
		this.otpRepository = otpRepository;
		this.userRepository = userRepository;
	}

	@Override
	@Transactional
	public Otp createOtp(Long userId) {
		User user = userRepository.findByUserIdAndIsDeletedFalse(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		// Expire any previous active OTPs for this user
		List<Otp> activeOtps = otpRepository.findByUserUserIdAndIsOtpExpiredFalse(userId);
		for (Otp existing : activeOtps) {
			existing.setIsOtpExpired(true);
		}
		if (!activeOtps.isEmpty()) {
			otpRepository.saveAll(activeOtps);
		}

		String otpCode = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
		LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES);
		Otp otp = new Otp(otpCode, user, expiresAt);
		return otpRepository.save(otp);
	}

	@Override
	public Otp getOtp(Long userId) {
		return otpRepository.findTopByUserUserIdOrderByCreatedAtDesc(userId).orElse(null);
	}

	@Override
	@Transactional
	public Otp deleteOtp(Long otpId) {
		Otp otp = otpRepository.findById(otpId).orElse(null);
		if (otp != null) {
			otpRepository.delete(otp);
		}
		return otp;
	}

	@Override
	public List<Otp> getAllExpiryOtp() {
		return otpRepository.findByIsOtpExpiredTrue();
	}

	@Override
	@Transactional
	public void deteleAllWhereIsExpiryTrue() {
		otpRepository.deleteByIsOtpExpiredTrue();
	}

	@Override
	@Transactional
	public Otp saveOtp(Otp otp) {
		return otpRepository.save(otp);
	}
}
