package org.kitabghar.payment_service.controllers;

import java.util.List;

import org.kitabghar.payment_service.dto.ApiResponse;
import org.kitabghar.payment_service.dto.CreatePaymentRequest;
import org.kitabghar.payment_service.dto.PaymentDto;
import org.kitabghar.payment_service.dto.UpdatePaymentStatusRequest;
import org.kitabghar.payment_service.enums.ResponseStatus;
import org.kitabghar.payment_service.security.JwtPrincipal;
import org.kitabghar.payment_service.service.IPaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

	private final IPaymentService paymentService;

	public PaymentController(IPaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping
	public ResponseEntity<ApiResponse<PaymentDto>> createPayment(
			@Valid @RequestBody CreatePaymentRequest request,
			@AuthenticationPrincipal JwtPrincipal principal) {
		PaymentDto payment = paymentService.createPayment(principal.userId(), request);
		return ResponseEntity
				.status(HttpStatus.CREATED)
				.body(new ApiResponse<>(
						HttpStatus.CREATED,
						ResponseStatus.SUCCESS,
						"Payment initiated successfully",
						payment
				));
	}

	@GetMapping("/my")
	public ResponseEntity<ApiResponse<List<PaymentDto>>> getMyPayments(
			@AuthenticationPrincipal JwtPrincipal principal) {
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Payments fetched successfully",
				paymentService.getPaymentsByUserId(principal.userId())
		));
	}

	@GetMapping("/{paymentId}")
	public ResponseEntity<ApiResponse<PaymentDto>> getPaymentById(
			@PathVariable Long paymentId,
			@AuthenticationPrincipal JwtPrincipal principal) {
		PaymentDto payment = paymentService.getPaymentById(paymentId);
		if (!payment.getUserId().equals(principal.userId()) && !principal.isAdmin()) {
			throw new AccessDeniedException("You are not authorized to view this payment");
		}
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Payment fetched successfully",
				payment
		));
	}

	@GetMapping("/order/{orderId}")
	public ResponseEntity<ApiResponse<List<PaymentDto>>> getPaymentsByOrder(
			@PathVariable String orderId,
			@AuthenticationPrincipal JwtPrincipal principal) {
		List<PaymentDto> payments = paymentService.getPaymentsByOrderId(orderId);
		if (!principal.isAdmin()) {
			payments = payments.stream()
					.filter(p -> p.getUserId().equals(principal.userId()))
					.toList();
		}
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Payments fetched successfully",
				payments
		));
	}

	@GetMapping("/admin/all")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<List<PaymentDto>>> getAllPayments() {
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"All payments fetched successfully",
				paymentService.getAllPayments()
		));
	}

	@PatchMapping("/admin/{paymentId}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<ApiResponse<PaymentDto>> updatePaymentStatus(
			@PathVariable Long paymentId,
			@Valid @RequestBody UpdatePaymentStatusRequest request) {
		PaymentDto updated = paymentService.updatePaymentStatus(paymentId, request.getStatus());
		return ResponseEntity.ok(new ApiResponse<>(
				HttpStatus.OK,
				ResponseStatus.SUCCESS,
				"Payment status updated successfully",
				updated
		));
	}
}
