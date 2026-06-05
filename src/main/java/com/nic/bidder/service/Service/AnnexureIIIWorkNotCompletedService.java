package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.Entity.Application.AnnexureIIIWorkNotCompleted;

import java.util.List;

public interface AnnexureIIIWorkNotCompletedService {

    AnnexureIIIWorkNotCompleted save(
            AnnexureIIIWorkNotCompletedRequest request);

    List<AnnexureIIIWorkNotCompleted> getByBidderId(
            Long bidderId);

    AnnexureIIIWorkNotCompleted update(
            Long id,
            AnnexureIIIWorkNotCompletedRequest request);

    void delete(Long id);
}