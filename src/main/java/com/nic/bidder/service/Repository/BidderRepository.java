package com.nic.bidder.service.Repository;

import com.nic.bidder.service.Entity.Bidder;
import com.nic.bidder.service.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BidderRepository extends JpaRepository<Bidder, Long> {
    Optional<Bidder> findByUserId(Users userId);
}
