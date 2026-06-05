package com.nic.bidder.service.Repository.Appliction;



import com.nic.bidder.service.Entity.Application.PwdGeneralDeclarations;
import com.nic.bidder.service.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PwdGeneralDeclarationsRepository
        extends JpaRepository<PwdGeneralDeclarations, Long> {

    Optional<PwdGeneralDeclarations> findByUserId(Users userId);
}
