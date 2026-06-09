package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.PwdBankerDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankerDetailsRepository extends JpaRepository<PwdBankerDetails, Long> {

    Optional<PwdBankerDetails> findByApplicationId_Id(Long applicationId);
}
