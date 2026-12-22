package org.kitabghar.user_service.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class OtpDto {

	private Long otpId;

	@NotBlank(message = "OTP is required")
	@Pattern(regexp = "^[0-9]{6}$", message = "OTP must be a 6-digit number")
	private String otp;

	@NotNull(message = "User ID is required")
	private Long userId;

	private Boolean isOtpExpired;
	private LocalDateTime createdAt;
	private LocalDateTime expiresAt;

	public OtpDto() {
	}

	public OtpDto(String otp, Long userId) {
		this.otp = otp;
		this.userId = userId;
	}

	public Long getOtpId() {
		return otpId;
	}

	public void setOtpId(Long otpId) {
		this.otpId = otpId;
	}

	public String getOtp() {
		return otp;
	}

	public void setOtp(String otp) {
		this.otp = otp;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Boolean getIsOtpExpired() {
		return isOtpExpired;
	}

	public void setIsOtpExpired(Boolean isOtpExpired) {
		this.isOtpExpired = isOtpExpired;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(LocalDateTime expiresAt) {
		this.expiresAt = expiresAt;
	}
}