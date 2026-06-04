package com.nic.bidder.service.Repository.Enlistment;

import com.nic.bidder.service.Entity.Enlistment.EnlistmentDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EnlistmentDocumentRepository extends JpaRepository<EnlistmentDocument, Long> {
    Optional<EnlistmentDocument> findByApplicationId_Id(Long applicationId);
}
