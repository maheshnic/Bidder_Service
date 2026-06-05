package com.nic.bidder.service.Repository.Appliction;

import com.nic.bidder.service.Entity.Application.AnnexureIVClientCertificate;
import com.nic.bidder.service.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnexureIVClientCertificateRepository
        extends JpaRepository<AnnexureIVClientCertificate, Long> {

    List<AnnexureIVClientCertificate> findByUserId(Users userId);
}
