package com.nic.bidder.service.Service;

import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface EBGRegistrationService {

    ResponseEntity<ApiResponse<Object>> applicationCoreDetails(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> verifyEbgMobile(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> confirmEbgMobile(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> getClassIIV(Long userId, String uuid);
}
