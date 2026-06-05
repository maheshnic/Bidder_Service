package com.nic.bidder.service.Repository.Appliction;


import com.nic.bidder.service.Entity.Application.AnnexureIII;

import com.nic.bidder.service.Entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnexureIIIRepository extends JpaRepository<AnnexureIII, Long> {

    List<AnnexureIII> findByUserId(Users userId);
}
