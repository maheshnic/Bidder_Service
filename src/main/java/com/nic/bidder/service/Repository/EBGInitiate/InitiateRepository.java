package com.nic.bidder.service.Repository.EBGInitiate;

import com.nic.bidder.service.Entity.EBGInitiate.Initiate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InitiateRepository extends JpaRepository<Initiate, Long> {
}
