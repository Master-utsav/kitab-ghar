package org.kitabghar.payment_service.repository;

import java.util.List;
import java.util.Optional;

import org.kitabghar.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
	List<Payment> findByUserId(Long userId);
	List<Payment> findByOrderId(String orderId);
	Optional<Payment> findByTransactionReference(String transactionReference);
}
