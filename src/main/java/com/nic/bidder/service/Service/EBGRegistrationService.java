package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.CoreDetails.GetUserApplicationDetailsDTO;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface EBGRegistrationService {

    ResponseEntity<ApiResponse<Object>> applicationCoreDetails(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> verifyEbgMobile(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> confirmEbgMobile(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<List<GetUserApplicationDetailsDTO>>> getClassIIV(Long userId, String uuid);
}
