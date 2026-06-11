package com.nic.bidder.service.Service;

import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface AnnexureIIIService {

    ResponseEntity<ApiResponse<Object>> save(Long userId, String uuid, String dataJson);

    ApplicationCoreDetails getLatestDraftApplication(Users users, String uuid, Long applicationId, String applicationUuid);


}
