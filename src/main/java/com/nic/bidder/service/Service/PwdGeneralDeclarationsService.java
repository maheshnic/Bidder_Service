package com.nic.bidder.service.Service;


import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsResponse;

public interface PwdGeneralDeclarationsService {

    PwdGeneralDeclarationsResponse save(
            PwdGeneralDeclarationsRequest request);

    PwdGeneralDeclarationsResponse getByBidderId(
            Long bidderId);

    PwdGeneralDeclarationsResponse update(
            Long id,
            PwdGeneralDeclarationsRequest request);

    void delete(Long id);
}