package com.nic.bidder.service.Repository.Master;

import com.nic.bidder.service.Entity.Master.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolesRepository extends JpaRepository<Roles, Long> {

    @Query("SELECT r FROM Roles r WHERE r.isActive = true ORDER BY r.priority ASC")
    List<Roles> findByIsActiveTrueAndIdInOrderByPriorityAsc();

    Optional<Roles> findById(Roles roles);
}
