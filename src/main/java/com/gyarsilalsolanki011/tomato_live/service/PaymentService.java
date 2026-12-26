package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.dto.request.PaymentRequest;
import com.gyarsilalsolanki011.tomato_live.model.entity.Payment;

public interface PaymentService {

    Payment initiatePayment(PaymentRequest request);

    Payment getPaymentByOrderId(Long orderId);

    Payment getPaymentByTransactionId(String transactionId);

    Payment verifyPayment(Long paymentId);

    Payment refundPayment(Long paymentId);

}
