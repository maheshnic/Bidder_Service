package com.nic.bidder.service.Service;

import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface IndicateActionService {

    ResponseEntity<ApiResponse<Object>> saveIndicateAction(
            Long userId, String uuid, String dataJson);
}
