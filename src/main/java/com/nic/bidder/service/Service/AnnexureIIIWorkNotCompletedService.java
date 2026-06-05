package com.nic.bidder.service.Service;

import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AnnexureIIIWorkNotCompletedService {

    ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson);
}
