package org.kitabghar.user_service.controllers;

import java.util.Map;

import org.kitabghar.user_service.dto.ApiResponse;
import org.kitabghar.user_service.dto.OtpDto;
import org.kitabghar.user_service.dto.UserDto;
import org.kitabghar.user_service.enums.ResponseStatus;
import org.kitabghar.user_service.service.OtpService;
import org.kitabghar.user_service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
@RequestMapping("/api/v1/otp")
public class OtpController {

	@Autowired
	private OtpService otpService;

	@Autowired
	private UserService userService;

	@Autowired
	private Environment env;

	private final RestClient restClient;

	public OtpController(RestClient.Builder restClientBuilder) {
		this.restClient = restClientBuilder.build();
	}

	@PostMapping("/send-otp")
	public ResponseEntity<ApiResponse<String>> sendOtpPostMapper(@RequestBody OtpDto otpDto) {
		Long userId = otpDto.getUserId();
		UserDto user = userService.getUser(userId);
		String email = user.getEmail();

		OtpDto newOtpDto = otpService.createOtp(userId);

		String html = """
				<div style="font-family: Arial, sans-serif; padding: 20px;">
				  <h2>Kitab Ghar - Email Verification</h2>
				  <p>Your OTP for email verification is:</p>
				  <h1 style="letter-spacing: 4px;">%s</h1>
				  <p>This code expires in 10 minutes.</p>
				</div>
				""".formatted(newOtpDto.getOtp());

		String mailServiceBaseUrl = env.getProperty("mail.service.base-url");
		String url = mailServiceBaseUrl + "/mail/otp/verify-email";

		Map<String, String> mailPayload = Map.of(
				"to", email,
				"html", html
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
}