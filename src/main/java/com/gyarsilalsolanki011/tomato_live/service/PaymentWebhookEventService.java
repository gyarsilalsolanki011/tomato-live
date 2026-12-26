package com.gyarsilalsolanki011.tomato_live.service;

public interface PaymentWebhookEventService {

    void processWebhook(
            String payload,
            String signature
    );

    boolean verifyWebhookSignature(
            String payload,
            String signature
    );

}
