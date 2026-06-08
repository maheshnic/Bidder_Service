package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.CoreDetails.IndicateActionRequest;
import com.nic.bidder.service.DTO.CoreDetails.IndicateActionResponse;

public interface IndicateActionService {

    IndicateActionResponse saveIndicateAction(
            IndicateActionRequest request);
}