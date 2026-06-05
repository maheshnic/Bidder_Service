package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.Payload.MachineryToolsPlantRequest;
import com.nic.bidder.service.Entity.Application.MachineryToolsPlant;

import java.util.List;

public interface MachineryToolsPlantService {

    MachineryToolsPlant save(
            MachineryToolsPlantRequest request);

    List<MachineryToolsPlant> getByBidderId(
            Long bidderId);

    MachineryToolsPlant update(
            Long id,
            MachineryToolsPlantRequest request);

    void delete(Long id);
}