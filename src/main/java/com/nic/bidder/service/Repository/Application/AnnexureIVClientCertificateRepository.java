package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnexureIVClientCertificateRepository extends JpaRepository<AnnexureIVClientCertificate, Long> {

    List<AnnexureIVClientCertificate> findByApplicationId_Id(Long applicationId);
}
