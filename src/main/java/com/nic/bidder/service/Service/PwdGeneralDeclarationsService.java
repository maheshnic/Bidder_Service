package com.nic.bidder.service.Service;


import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsResponse;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface PwdGeneralDeclarationsService {

    ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> getByUserId(Long userId, String uuid);

    PwdGeneralDeclarationsResponse update(
            Long id,
            PwdGeneralDeclarationsRequest request);

    void delete(Long id);
}
