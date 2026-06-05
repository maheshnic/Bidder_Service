package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIIIWorkNotCompleted;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AnnexureIIIWorkNotCompletedService {

    ResponseEntity<ApiResponse<Object>> save(Long userId, String dataJson);

    ResponseEntity<ApiResponse<Object>> getByUserId(Long userId);

    AnnexureIIIWorkNotCompleted update(
            Long id,
            AnnexureIIIWorkNotCompletedRequest request);

    void delete(Long id);
}
