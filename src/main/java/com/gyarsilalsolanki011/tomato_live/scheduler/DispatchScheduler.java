package com.gyarsilalsolanki011.tomato_live.scheduler;

import com.gyarsilalsolanki011.tomato_live.service.DispatchOfferService;

import lombok.RequiredArgsConstructor;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DispatchScheduler {

    private final DispatchOfferService dispatchOfferService;

    @Scheduled(fixedDelay = 30000)
    public void expireDispatchOffers() {
        dispatchOfferService.expireOffers();
    }
}
