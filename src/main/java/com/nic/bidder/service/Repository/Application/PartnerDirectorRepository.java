package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.PartnerDirectorDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartnerDirectorRepository extends JpaRepository<PartnerDirectorDetails, Long> {

    List<PartnerDirectorDetails> findByApplicationId_Id(Long applicationId);
}
