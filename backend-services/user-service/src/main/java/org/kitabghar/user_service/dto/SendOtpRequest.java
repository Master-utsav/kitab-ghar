package org.kitabghar.user_service.dto;

import jakarta.validation.constraints.NotNull;

public class SendOtpRequest {

	@NotNull(message = "User ID is required")
	private Long userId;

	public SendOtpRequest() {
	}

	public SendOtpRequest(Long userId) {
		this.userId = userId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}
}
