package org.kitabghar.payment_service.service;

import java.util.List;
import java.util.UUID;

import org.kitabghar.payment_service.dto.CreatePaymentRequest;
import org.kitabghar.payment_service.dto.PaymentDto;
import org.kitabghar.payment_service.entity.Payment;
import org.kitabghar.payment_service.enums.PaymentStatus;
import org.kitabghar.payment_service.exception.ResourceNotFoundException;
import org.kitabghar.payment_service.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService implements IPaymentService {

	private final PaymentRepository paymentRepository;

	public PaymentService(PaymentRepository paymentRepository) {
		this.paymentRepository = paymentRepository;
	}

	@Override
	@Transactional
	public PaymentDto createPayment(Long userId, CreatePaymentRequest request) {
		Payment payment = new Payment();
		payment.setOrderId(request.getOrderId().trim());
		payment.setUserId(userId);
		payment.setBookId(request.getBookId());
		payment.setAmount(request.getAmount());
		payment.setCurrency(request.getCurrency() != null && !request.getCurrency().isBlank()
				? request.getCurrency().trim().toUpperCase()
				: "INR");
		payment.setPaymentMethod(request.getPaymentMethod());
		payment.setStatus(PaymentStatus.PENDING);
		payment.setTransactionReference("TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());

		return toDto(paymentRepository.save(payment));
	}

	@Override
	public PaymentDto getPaymentById(Long paymentId) {
		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
		return toDto(payment);
	}

	@Override
	public List<PaymentDto> getPaymentsByUserId(Long userId) {
		return paymentRepository.findByUserId(userId).stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	public List<PaymentDto> getPaymentsByOrderId(String orderId) {
		return paymentRepository.findByOrderId(orderId.trim()).stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	public List<PaymentDto> getAllPayments() {
		return paymentRepository.findAll().stream()
				.map(this::toDto)
				.toList();
	}

	@Override
	@Transactional
	public PaymentDto updatePaymentStatus(Long paymentId, PaymentStatus status) {
		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));
		payment.setStatus(status);
		return toDto(paymentRepository.save(payment));
	}

	private PaymentDto toDto(Payment payment) {
		PaymentDto dto = new PaymentDto();
		dto.setPaymentId(payment.getPaymentId());
		dto.setOrderId(payment.getOrderId());
		dto.setUserId(payment.getUserId());
		dto.setBookId(payment.getBookId());
		dto.setAmount(payment.getAmount());
		dto.setCurrency(payment.getCurrency());
		dto.setPaymentMethod(payment.getPaymentMethod());
		dto.setStatus(payment.getStatus());
		dto.setTransactionReference(payment.getTransactionReference());
		dto.setCreatedAt(payment.getCreatedAt());
		dto.setUpdatedAt(payment.getUpdatedAt());
		return dto;
	}
}
