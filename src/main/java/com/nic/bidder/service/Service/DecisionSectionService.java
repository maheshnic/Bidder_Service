package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.CoreDetails.DecisionSectionRequest;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface DecisionSectionService {

    ResponseEntity<ApiResponse<Object>> saveDecisionSection( 
        Long userId,
        String uuid,
        String dataJson
    );
}