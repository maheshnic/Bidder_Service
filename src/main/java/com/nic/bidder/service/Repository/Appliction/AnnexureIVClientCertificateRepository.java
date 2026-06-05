package com.nic.bidder.service.Repository.Appliction;

import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnexureIVClientCertificateRepository
        extends JpaRepository<AnnexureIVClientCertificate, Long> {


    List<AnnexureIVClientCertificate> findByApplicationId_Id(Long applicationId);
}
