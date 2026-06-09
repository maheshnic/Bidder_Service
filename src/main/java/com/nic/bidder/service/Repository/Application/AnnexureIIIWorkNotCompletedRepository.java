package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.AnnexureIIIWorkNotCompleted;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnexureIIIWorkNotCompletedRepository extends JpaRepository<AnnexureIIIWorkNotCompleted, Long> {

    List<AnnexureIIIWorkNotCompleted> findByApplicationId_Id(Long applicationId);
}
