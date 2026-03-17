package com.nic.bidder.service.Repository.Master;

import com.nic.bidder.service.Entity.Master.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolesRepository extends JpaRepository<Roles, Long> {
}
