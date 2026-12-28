package com.gyarsilalsolanki011.tomato_live.service.impl;

import com.gyarsilalsolanki011.tomato_live.exception.BadRequestException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceAlreadyExistsException;
import com.gyarsilalsolanki011.tomato_live.exception.ResourceNotFoundException;
import com.gyarsilalsolanki011.tomato_live.model.dto.request.PaymentRequest;
import com.gyarsilalsolanki011.tomato_live.model.entity.Order;
import com.gyarsilalsolanki011.tomato_live.model.entity.Payment;
import com.gyarsilalsolanki011.tomato_live.model.enums.PaymentStatus;
import com.gyarsilalsolanki011.tomato_live.repository.OrderRepository;
import com.gyarsilalsolanki011.tomato_live.repository.PaymentRepository;
import com.gyarsilalsolanki011.tomato_live.service.PaymentService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;


    // --------------------------------------------------
    // INITIATE PAYMENT
    // --------------------------------------------------

    @Override
    public Payment initiatePayment(PaymentRequest request) {

        Long orderId = request.orderId();

        // Check whether order exists
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + orderId
                        )
                );

        // Prevent multiple payments for the same order
        if (paymentRepository.existsByOrder_Id(orderId)) {

            throw new ResourceAlreadyExistsException(
                    "Payment already exists for order ID: " + orderId
            );
        }

        // Generate transaction ID
        String transactionId = "TXN-" +
                UUID.randomUUID().toString().replace("-", "")
                        .toUpperCase();

        // Create payment
        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setTransactionId(transactionId);
        payment.setAmount(order.getTotal());
        payment.setStatus(PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);

        log.info(
                "Payment initiated successfully. Order ID: {}, Transaction ID: {}",
                orderId,
                transactionId
        );

        return savedPayment;
    }


    // --------------------------------------------------
    // GET PAYMENT BY ORDER ID
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId) {

        return paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found for order ID: " + orderId
                        )
                );
    }


    // --------------------------------------------------
    // GET PAYMENT BY TRANSACTION ID
    // --------------------------------------------------

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentByTransactionId(String transactionId) {

        return paymentRepository.findByTransactionId(transactionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found with transaction ID: "
                                        + transactionId
                        )
                );
    }


    // --------------------------------------------------
    // VERIFY PAYMENT
    // --------------------------------------------------

    @Override
    public Payment verifyPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found with ID: " + paymentId
                        )
                );

        // Already successful
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return payment;
        }

        // Only pending payments can be verified
        if (payment.getStatus() != PaymentStatus.PENDING) {

            throw new BadRequestException(
                    "Only pending payments can be verified."
            );
        }

        /*
         * MOCK PAYMENT VERIFICATION
         *
         * In production:
         * Verify payment using Razorpay/Stripe API.
         *
         * Currently marking payment as SUCCESS
         * to simulate successful gateway verification.
         */

        payment.setStatus(PaymentStatus.SUCCESS);

        Payment verifiedPayment = paymentRepository.save(payment);

        log.info(
                "Payment verified successfully. Payment ID: {}, Transaction ID: {}",
                paymentId,
                payment.getTransactionId()
        );

        return verifiedPayment;
    }


    // --------------------------------------------------
    // REFUND PAYMENT
    // --------------------------------------------------

    @Override
    public Payment refundPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found with ID: " + paymentId
                        )
                );

        // Prevent duplicate refunds
        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            return payment;
        }

        // Only successful payments can be refunded
        if (payment.getStatus() != PaymentStatus.SUCCESS) {

            throw new BadRequestException(
                    "Only successful payments can be refunded."
            );
        }

        /*
         * MOCK REFUND PROCESSING
         *
         * In production:
         * Initiate refund using Razorpay/Stripe API.
         */

        payment.setStatus(PaymentStatus.REFUNDED);

        Payment refundedPayment = paymentRepository.save(payment);

        log.info(
                "Payment refunded successfully. Payment ID: {}, Transaction ID: {}",
                paymentId,
                payment.getTransactionId()
        );

        return refundedPayment;
    }

}
