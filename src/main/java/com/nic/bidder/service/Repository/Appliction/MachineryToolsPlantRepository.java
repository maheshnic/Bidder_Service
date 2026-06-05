package com.nic.bidder.service.Repository.Appliction;

import com.nic.bidder.service.Entity.Application.MachineryToolsPlant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MachineryToolsPlantRepository
        extends JpaRepository<MachineryToolsPlant, Long> {

    List<MachineryToolsPlant> findByApplicationId_Id(Long applicationId);
}
