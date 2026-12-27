
package com.shopsphere.payment_service.service;

import com.shopsphere.payment_service.dto.PaymentRequest;
import com.shopsphere.payment_service.dto.PaymentResponse;
import com.shopsphere.payment_service.entity.Payment;
import com.shopsphere.payment_service.exception.DuplicatePaymentException;
import com.shopsphere.payment_service.exception.PaymentNotFoundException;
import com.shopsphere.payment_service.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;

	public PaymentService(PaymentRepository paymentRepository) {
		this.paymentRepository = paymentRepository;
	}

//	@Transactional
//	public PaymentResponse processPayment(PaymentRequest request) {
//
//		// 1. Prevent duplicate successful payment
//		if (paymentRepository.existsByOrderIdAndStatus(request.getOrderId(), "SUCCESS")) {
//
//			throw new DuplicatePaymentException("Payment already completed for order: " + request.getOrderId());
//		}
//
//		Payment payment = new Payment();
//
//		payment.setOrderId(request.getOrderId());
//		payment.setAmount(request.getAmount());
//		payment.setPaymentMethod(request.getPaymentMethod());
//
//		// 2. Force SUCCESS for timeout testing
//		boolean paymentSuccessful = true;
//
//		if (paymentSuccessful) {
//			payment.setStatus("SUCCESS");
//			payment.setTransactionId("TXN-" + UUID.randomUUID());
//		} else {
//			payment.setStatus("FAILED");
//			payment.setTransactionId(null);
//		}
//
//		payment.setPaymentDate(LocalDateTime.now());
//
//		// 3. Save payment FIRST
//		Payment savedPayment = paymentRepository.save(payment);
//
//		// 4. Simulate slow payment response
//		try {
//			Thread.sleep(15000);
//		} catch (InterruptedException ex) {
//			Thread.currentThread().interrupt();
//			throw new RuntimeException(ex);
//		}
//
//		// 5. Return response after 15 seconds
//		return convertToResponse(savedPayment);
//	}

	public PaymentResponse processPaymentWithDelay(PaymentRequest request) {

		PaymentResponse response = processPayment(request);

		try {
			Thread.sleep(1000);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new RuntimeException(ex);
		}

		return response;
	}

	@Transactional
	public PaymentResponse processPayment(PaymentRequest request) {

		if (paymentRepository.existsByOrderIdAndStatus(request.getOrderId(), "SUCCESS")) {

			throw new DuplicatePaymentException("Payment already completed for order: " + request.getOrderId());
		}

		Payment payment = new Payment();

		payment.setOrderId(request.getOrderId());
		payment.setAmount(request.getAmount());
		payment.setPaymentMethod(request.getPaymentMethod());
		payment.setStatus("SUCCESS");
		payment.setTransactionId("TXN-" + UUID.randomUUID());
		payment.setPaymentDate(LocalDateTime.now());

		Payment savedPayment = paymentRepository.save(payment);

		return convertToResponse(savedPayment);
	}

	@Transactional(readOnly = true)
	public PaymentResponse getPaymentById(Long paymentId) {

		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new PaymentNotFoundException("Payment not found with id: " + paymentId));

		return convertToResponse(payment);
	}

	@Transactional(readOnly = true)
	public List<PaymentResponse> getPaymentsByOrderId(Long orderId) {

		return paymentRepository.findByOrderId(orderId).stream().map(this::convertToResponse).toList();
	}

	private PaymentResponse convertToResponse(Payment payment) {

		PaymentResponse response = new PaymentResponse();

		response.setPaymentId(payment.getId());
		response.setOrderId(payment.getOrderId());
		response.setAmount(payment.getAmount());
		response.setPaymentMethod(payment.getPaymentMethod());
		response.setStatus(payment.getStatus());
		response.setTransactionId(payment.getTransactionId());
		response.setPaymentDate(payment.getPaymentDate());

		response.setMessage("SUCCESS".equals(payment.getStatus()) ? "Payment successful" : "Payment failed");

		return response;
	}
}
