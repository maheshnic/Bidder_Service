package com.nic.bidder.service.Repository.EBGInitiate;

import com.nic.bidder.service.Entity.EBGInitiate.Initiate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InitiateRepository extends JpaRepository<Initiate, Long> {

    List<Initiate> findByUserId_IdAndUserUuidAndEbgChallanNoIsNotNullOrderByCreatedAtDesc(Long userId, String userUuid);
    Optional<Initiate> findByIdAndUserId_IdAndUserUuidAndEbgChallanDocUuidAndEbgChallanNoIsNotNull(Long id, Long userId, String userUuid, String ebgChallanDocUuid);
}
