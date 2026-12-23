package org.kitabghar.payment_service.dto;

import org.kitabghar.payment_service.enums.PaymentStatus;

import jakarta.validation.constraints.NotNull;

public class UpdatePaymentStatusRequest {

	@NotNull(message = "Payment status is required")
	private PaymentStatus status;

	public UpdatePaymentStatusRequest() {
	}

	public PaymentStatus getStatus() {
		return status;
	}

	public void setStatus(PaymentStatus status) {
		this.status = status;
	}
}
