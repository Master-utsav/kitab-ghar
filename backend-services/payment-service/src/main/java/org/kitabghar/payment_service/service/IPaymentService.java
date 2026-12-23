package org.kitabghar.payment_service.service;

import java.util.List;

import org.kitabghar.payment_service.dto.CreatePaymentRequest;
import org.kitabghar.payment_service.dto.PaymentDto;
import org.kitabghar.payment_service.enums.PaymentStatus;

public interface IPaymentService {
	PaymentDto createPayment(Long userId, CreatePaymentRequest request);
	PaymentDto getPaymentById(Long paymentId);
	List<PaymentDto> getPaymentsByUserId(Long userId);
	List<PaymentDto> getPaymentsByOrderId(String orderId);
	List<PaymentDto> getAllPayments();
	PaymentDto updatePaymentStatus(Long paymentId, PaymentStatus status);
}
