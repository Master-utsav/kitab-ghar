package org.kitabghar.user_service.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;

import org.kitabghar.user_service.dao.IOtpDao;
import org.kitabghar.user_service.dto.OtpDto;
import org.kitabghar.user_service.entity.Otp;
import org.kitabghar.user_service.exception.InvalidOtpException;
import org.kitabghar.user_service.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OtpService implements IOtpService {

	private final IOtpDao otpDao;
	private final IUserService userService;

	public OtpService(IOtpDao otpDao, IUserService userService) {
		this.otpDao = otpDao;
		this.userService = userService;
	}

	@Override
	@Transactional
	public OtpDto createOtp(Long userId) {
		Otp otp = otpDao.createOtp(userId);
		return toDto(otp);
	}

	@Override
	public OtpDto getOtp(Long userId) {
		Otp otp = otpDao.getOtp(userId);
		if (otp == null) {
			throw new ResourceNotFoundException("No OTP found for user id: " + userId);
		}
		return toDto(otp);
	}

	@Override
	@Transactional
	public boolean verifyOtp(Long userId, String otpCode) {
		Otp otp = otpDao.getOtp(userId);
		if (otp == null) {
			throw new InvalidOtpException("No active OTP found for user id: " + userId);
		}
		if (Boolean.TRUE.equals(otp.getIsOtpExpired())) {
			throw new InvalidOtpException("OTP has already been used or expired");
		}
		if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
			otp.setIsOtpExpired(true);
			otpDao.saveOtp(otp);
			throw new InvalidOtpException("OTP has expired");
		}

		boolean matches = MessageDigest.isEqual(
				otp.getOtp().getBytes(StandardCharsets.UTF_8),
				otpCode.trim().getBytes(StandardCharsets.UTF_8)
		);
		if (!matches) {
			throw new InvalidOtpException("Invalid OTP code");
		}

		otp.setIsOtpExpired(true);
		otpDao.saveOtp(otp);
		userService.markEmailVerified(userId);
		return true;
	}

	@Override
	@Transactional
	public OtpDto deleteOtp(Long otpId) {
		Otp deleted = otpDao.deleteOtp(otpId);
		if (deleted == null) {
			throw new ResourceNotFoundException("OTP not found with id: " + otpId);
		}
		return toDto(deleted);
	}

	@Override
	public List<OtpDto> getAllExpiryOtp() {
		return otpDao.getAllExpiryOtp().stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	@Transactional
	public void deteleAllWhereIsExpiryTrue() {
		otpDao.deteleAllWhereIsExpiryTrue();
	}

	private OtpDto toDto(Otp otp) {
		OtpDto dto = new OtpDto();
		dto.setOtpId(otp.getOtpId());
		dto.setOtp(otp.getOtp());
		dto.setUserId(otp.getUser().getUserId());
		dto.setIsOtpExpired(otp.getIsOtpExpired());
		dto.setCreatedAt(otp.getCreatedAt());
		dto.setExpiresAt(otp.getExpiresAt());
		return dto;
	}
}
