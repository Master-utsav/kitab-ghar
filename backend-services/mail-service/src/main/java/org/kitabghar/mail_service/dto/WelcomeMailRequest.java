package org.kitabghar.mail_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class WelcomeMailRequest {

	@NotBlank(message = "Recipient email is required")
	@Email(message = "Please provide a valid recipient email")
	private String to;

	@NotBlank(message = "User name is required")
	private String userName;

	public WelcomeMailRequest() {
	}

	public String getTo() {
		return to;
	}

	public void setTo(String to) {
		this.to = to;
	}

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}
}
