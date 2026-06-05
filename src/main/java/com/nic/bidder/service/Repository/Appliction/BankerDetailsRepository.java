package com.nic.bidder.service.Repository.Appliction;


import com.nic.bidder.service.Entity.Application.PwdBankerDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankerDetailsRepository
        extends JpaRepository<PwdBankerDetails, Long> {

    Optional<PwdBankerDetails>
    findByApplicationId_Id(Long applicationId);
}
