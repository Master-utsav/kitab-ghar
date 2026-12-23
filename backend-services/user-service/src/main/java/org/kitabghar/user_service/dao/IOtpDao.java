package org.kitabghar.user_service.dao;

import java.util.List;

import org.kitabghar.user_service.entity.Otp;

public interface IOtpDao {
	Otp createOtp(Long userId);
	Otp getOtp(Long userId);
	Otp deleteOtp(Long otpId);
	List<Otp> getAllExpiryOtp();
	void deteleAllWhereIsExpiryTrue();
	Otp saveOtp(Otp otp);
}
