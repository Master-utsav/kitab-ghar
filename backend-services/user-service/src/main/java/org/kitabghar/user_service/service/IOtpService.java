package org.kitabghar.user_service.service;

import java.util.List;

import org.kitabghar.user_service.dto.OtpDto;

public interface IOtpService {
	OtpDto createOtp(Long userId);
	OtpDto getOtp(Long userId);
	boolean verifyOtp(Long userId, String otpCode);
	OtpDto deleteOtp(Long otpId);
	List<OtpDto> getAllExpiryOtp();
	void deteleAllWhereIsExpiryTrue();
}
