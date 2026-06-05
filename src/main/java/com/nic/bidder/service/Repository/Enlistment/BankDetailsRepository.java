package com.nic.bidder.service.Repository.Enlistment;

import com.nic.bidder.service.Entity.Enlistment.BankDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BankDetailsRepository extends JpaRepository<BankDetails, Long> {
    Optional<BankDetails> findByApplicationId_Id(Long applicationId);
}
