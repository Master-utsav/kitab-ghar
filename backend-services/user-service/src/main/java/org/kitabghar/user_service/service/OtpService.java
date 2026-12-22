package org.kitabghar.user_service.service;

import java.util.List;

import org.kitabghar.user_service.dto.OtpDto;
import org.springframework.stereotype.Service;

@Service
public class OtpService implements IOtpService{

	@Override
	public OtpDto createOtp(Long userId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public OtpDto getOtp(Long userId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public OtpDto deleteOtp(Long otpId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<OtpDto> getAllExpiryOtp() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deteleAllWhereIsExpiryTrue() {
		// TODO Auto-generated method stub
		
	}

}
