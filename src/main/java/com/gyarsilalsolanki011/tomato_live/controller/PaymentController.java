package com.gyarsilalsolanki011.tomato_live.controller;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.PaymentRequest;
import com.gyarsilalsolanki011.tomato_live.model.entity.Payment;
import com.gyarsilalsolanki011.tomato_live.service.PaymentService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Validated
public class PaymentController {

    private final PaymentService paymentService;


    // --------------------------------------------------
    // INITIATE PAYMENT
    // --------------------------------------------------

    @PostMapping
    public ResponseEntity<Payment> initiatePayment(
            @Valid @RequestBody PaymentRequest request
    ) {

        Payment payment = paymentService.initiatePayment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(payment);
    }


    // --------------------------------------------------
    // GET PAYMENT BY ORDER ID
    // --------------------------------------------------

    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(
            @PathVariable @Positive Long orderId
    ) {

        Payment payment = paymentService.getPaymentByOrderId(orderId);

        return ResponseEntity.ok(payment);
    }


    // --------------------------------------------------
    // GET PAYMENT BY TRANSACTION ID
    // --------------------------------------------------

    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<Payment> getPaymentByTransactionId(
            @PathVariable String transactionId
    ) {

        Payment payment = paymentService.getPaymentByTransactionId(
                transactionId
        );

        return ResponseEntity.ok(payment);
    }


    // --------------------------------------------------
    // VERIFY PAYMENT
    // --------------------------------------------------

    @PostMapping("/{paymentId}/verify")
    public ResponseEntity<Payment> verifyPayment(
            @PathVariable @Positive Long paymentId
    ) {

        Payment payment = paymentService.verifyPayment(paymentId);

        return ResponseEntity.ok(payment);
    }


    // --------------------------------------------------
    // REFUND PAYMENT
    // --------------------------------------------------

    @PostMapping("/{paymentId}/refund")
    public ResponseEntity<Payment> refundPayment(
            @PathVariable @Positive Long paymentId
    ) {

        Payment payment = paymentService.refundPayment(paymentId);

        return ResponseEntity.ok(payment);
    }

}
