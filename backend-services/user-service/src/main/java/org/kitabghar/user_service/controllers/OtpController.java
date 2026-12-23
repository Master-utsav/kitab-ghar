package org.kitabghar.user_service.controllers;

import java.util.Map;

import org.kitabghar.user_service.dto.ApiResponse;
import org.kitabghar.user_service.dto.OtpDto;
import org.kitabghar.user_service.dto.SendOtpRequest;
import org.kitabghar.user_service.dto.UserDto;
import org.kitabghar.user_service.dto.VerifyOtpRequest;
import org.kitabghar.user_service.enums.ResponseStatus;
import org.kitabghar.user_service.service.IOtpService;
import org.kitabghar.user_service.service.IUserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/otp")
public class OtpController {

	private final IOtpService otpService;
	private final IUserService userService;
	private final RestClient restClient;
	private final String mailServiceBaseUrl;

	public OtpController(
			IOtpService otpService,
			IUserService userService,
			RestClient.Builder restClientBuilder,
			@Value("${mail.service.base-url:http://localhost:8082}") String mailServiceBaseUrl) {
		this.otpService = otpService;
		this.userService = userService;
		this.restClient = restClientBuilder.build();
		this.mailServiceBaseUrl = mailServiceBaseUrl;
	}

	@PostMapping("/send-otp")
	public ResponseEntity<ApiResponse<String>> sendOtpPostMapper(@Valid @RequestBody SendOtpRequest request) {
		Long userId = request.getUserId();
		UserDto user = userService.getUser(userId);
		String email = user.getEmail();

		OtpDto newOtpDto = otpService.createOtp(userId);

		String url = mailServiceBaseUrl + "/mail/auth/send-otp";
		Map<String, String> mailPayload = Map.of(
				"to", email,
				"otp", newOtpDto.getOtp(),
				"userName", user.getUserName()
		);

		restClient.post()
				.uri(url)
				.contentType(MediaType.APPLICATION_JSON)
				.body(mailPayload)
				.retrieve()
				.toBodilessEntity();

		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(
						HttpStatus.OK,
						ResponseStatus.SUCCESS,
						"OTP sent successfully",
						email
				));
	}

	@PostMapping("/verify-otp")
	public ResponseEntity<ApiResponse<Boolean>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
		boolean verified = otpService.verifyOtp(request.getUserId(), request.getOtp());
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(
						HttpStatus.OK,
						ResponseStatus.SUCCESS,
						"Email verified successfully",
						verified
				));
	}

	@DeleteMapping("/admin/cleanup-expired")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<Void>> cleanupExpiredOtps() {
		otpService.deteleAllWhereIsExpiryTrue();
		return ResponseEntity
				.status(HttpStatus.OK)
				.body(new ApiResponse<>(
						HttpStatus.OK,
						ResponseStatus.SUCCESS,
						"Expired OTPs deleted successfully",
						null
				));
	}
}
