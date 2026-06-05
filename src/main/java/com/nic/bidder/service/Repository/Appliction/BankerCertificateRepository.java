package com.nic.bidder.service.Repository.Appliction;


import com.nic.bidder.service.Entity.Application.PwdBankerCertificate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BankerCertificateRepository
        extends JpaRepository<PwdBankerCertificate, Long> {

    Optional<PwdBankerCertificate>
    findByApplicationId_Id(Long applicationId);
}
