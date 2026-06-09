package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.PwdBackgroundDeclaration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PwdBackgroundDeclarationRepository extends JpaRepository<PwdBackgroundDeclaration, Long> {

    Optional<PwdBackgroundDeclaration> findByApplicationId_Id(Long applicationId);
}
