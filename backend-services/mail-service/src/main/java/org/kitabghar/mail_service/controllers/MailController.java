package org.kitabghar.mail_service.controllers;

import org.kitabghar.mail_service.dto.ApiResponse;
import org.kitabghar.mail_service.dto.NewBookNotificationRequest;
import org.kitabghar.mail_service.dto.OtpMailRequest;
import org.kitabghar.mail_service.dto.WelcomeMailRequest;
import org.kitabghar.mail_service.enums.ResponseStatus;
import org.kitabghar.mail_service.service.IMailService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/mail")
public class MailController {

	private final IMailService mailService;

	public MailController(IMailService mailService) {
		this.mailService = mailService;
	}

	@PostMapping("/auth/send-otp")
	public ResponseEntity<ApiResponse<String>> sendOtp(@Valid @RequestBody OtpMailRequest request) {
		mailService.sendOtpEmail(request);
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(
						HttpStatus.OK,
						ResponseStatus.SUCCESS,
						"OTP email sent successfully",
						request.getTo()
				));
	}

	@PostMapping("/user/welcome")
	public ResponseEntity<ApiResponse<String>> sendWelcome(@Valid @RequestBody WelcomeMailRequest request) {
		mailService.sendWelcomeEmail(request);
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(
						HttpStatus.OK,
						ResponseStatus.SUCCESS,
						"Welcome email sent successfully",
						request.getTo()
				));
	}

	@PostMapping("/admin/new-book-notification")
	public ResponseEntity<ApiResponse<String>> sendNewBookNotification(
			@Valid @RequestBody NewBookNotificationRequest request) {
		mailService.sendNewBookNotification(request);
		String targetSummary = request.getTo() != null && !request.getTo().isBlank()
				? request.getTo()
				: (request.getRecipients() != null ? String.join(", ", request.getRecipients()) : "");
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(
						HttpStatus.OK,
						ResponseStatus.SUCCESS,
						"New book notification email sent successfully",
						targetSummary
				));
	}
}
