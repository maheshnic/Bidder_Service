package com.nic.bidder.service.Service;

import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface EBGChallanService {

    ResponseEntity<ApiResponse<Object>> generateChallan(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> getChallanList(Long userId, String uuid);

    ResponseEntity<ApiResponse<Object>> getChallanDoc(Long userId, String uuid, String dataJson);
}
