package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Payload.AnnexureIVClientCertificateRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AnnexureIVClientCertificateService {

    ResponseEntity<ApiResponse<Object>> save(Long userId, String dataJson);

    ResponseEntity<ApiResponse<Object>> getByUserId(Long userId);

    AnnexureIVClientCertificate update(
            Long id,
            AnnexureIVClientCertificateRequest request);

    void delete(Long id);
}
