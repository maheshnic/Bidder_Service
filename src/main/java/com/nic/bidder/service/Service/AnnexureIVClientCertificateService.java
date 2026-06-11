package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Payload.AnnexureIVClientCertificateRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;

public interface AnnexureIVClientCertificateService {
    ApplicationCoreDetails getLatestDraftApplication(
        Users users,
        String uuid,
        Long applicationId,
        String applicationUuid);

    ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> getByUserId(Long userId, String uuid, String dataJson);

    
}
