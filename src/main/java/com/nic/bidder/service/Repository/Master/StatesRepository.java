package com.nic.bidder.service.Repository.Master;

import com.nic.bidder.service.Entity.Master.States;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatesRepository extends JpaRepository<States, Long> {

    Optional<States> findByStateLgdCode(Long state_lgd);
}
