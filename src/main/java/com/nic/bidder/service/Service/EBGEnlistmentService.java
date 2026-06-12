package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Enlistment.EnlistmentStatusDTO;
import com.nic.bidder.service.DTO.Enlistment.OfficeAddressExtendDTO;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface EBGEnlistmentService {

    ResponseEntity<ApiResponse<Object>> enlistmentDetails(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> getUserEnlistments(Long userId, String uuid);

    ResponseEntity<ApiResponse<Object>> verifyEbgMobile(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> confirmEbgMobile(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> submitEnlistmentDocuments(Long userId, String uuid, String dataJson);

    ResponseEntity<ApiResponse<Object>> getEnlistmentDoc(Long userId, String uuid, String dataJson);

    Object enlistmentStatusUpdate(EnlistmentStatusDTO dto);

    ResponseEntity<ApiResponse<Object>> getEnlistmentPendingList(Long userId, String uuid);

    ResponseEntity<ApiResponse<Object>> getEnlistmentApprovedList(Long userId, String uuid);

    ResponseEntity<ApiResponse<Object>> getEnlistmentRejectedList(Long userId, String uuid);

    String resolveClassOfContractorName(Long classOfContractor);
}
