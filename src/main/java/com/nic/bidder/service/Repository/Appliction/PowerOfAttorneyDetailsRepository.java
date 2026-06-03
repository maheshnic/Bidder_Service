package com.nic.bidder.service.Repository.Appliction;

import com.nic.bidder.service.Entity.Application.PowerOfAttorneyDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PowerOfAttorneyDetailsRepository extends JpaRepository<PowerOfAttorneyDetails, Long> {
}
