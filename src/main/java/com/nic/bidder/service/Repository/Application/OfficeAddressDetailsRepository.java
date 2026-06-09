package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.OfficeAddressDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OfficeAddressDetailsRepository extends JpaRepository<OfficeAddressDetails, Long> {
}
