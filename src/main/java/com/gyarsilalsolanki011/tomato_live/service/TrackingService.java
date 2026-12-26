package com.gyarsilalsolanki011.tomato_live.service;

import com.gyarsilalsolanki011.tomato_live.model.dto.response.TrackingResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface TrackingService {

    TrackingResponse getOrderTracking(Long orderId);

    SseEmitter subscribeToOrderTracking(Long orderId);

    void publishTrackingUpdate(Long orderId);

    Double calculateETA(Long orderId);

}
