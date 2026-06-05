package com.nic.bidder.service.Repository.Appliction;

import com.nic.bidder.service.Entity.Application.AnnexureIIIWorkNotCompleted;
import com.nic.bidder.service.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnexureIIIWorkNotCompletedRepository extends JpaRepository<AnnexureIIIWorkNotCompleted, Long> {

    List<AnnexureIIIWorkNotCompleted> findByUserId(Users userId);
}
