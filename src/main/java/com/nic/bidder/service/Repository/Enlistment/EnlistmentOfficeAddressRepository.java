package com.nic.bidder.service.Repository.Enlistment;

import com.nic.bidder.service.Entity.Enlistment.EnlistmentOfficeAddressDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EnlistmentOfficeAddressRepository extends JpaRepository<EnlistmentOfficeAddressDetails, Long> {
    Optional<EnlistmentOfficeAddressDetails> findByApplicationId_Id(Long applicationId);
}
