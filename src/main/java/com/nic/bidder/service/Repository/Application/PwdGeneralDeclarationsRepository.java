package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.PwdGeneralDeclarations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PwdGeneralDeclarationsRepository extends JpaRepository<PwdGeneralDeclarations, Long> {

    Optional<PwdGeneralDeclarations> findByApplicationId_Id(Long applicationId);
}