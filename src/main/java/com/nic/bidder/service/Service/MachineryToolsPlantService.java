package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Payload.MachineryToolsPlantRequest;
import com.nic.bidder.service.Entity.Application.MachineryToolsPlant;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface MachineryToolsPlantService {

    ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> getByUserId(Long userId, String uuid, String dataJson);

    MachineryToolsPlant update(
            Long id,
            MachineryToolsPlantRequest request);

    void delete(Long id);
}
