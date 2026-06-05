package com.nic.bidder.service.Service;
import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIRequest;
import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIResponse;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AnnexureIIIService {

    ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson);

    void delete(Long id);
}
