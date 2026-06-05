package com.nic.bidder.service.Repository.Appliction;

import com.nic.bidder.service.Entity.Application.MachineryToolsPlant;
import com.nic.bidder.service.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MachineryToolsPlantRepository
        extends JpaRepository<MachineryToolsPlant, Long> {

    List<MachineryToolsPlant> findByUserId(Users userId);
}
