package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.DecisionFooterNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DecisionFooterNoteRepository extends JpaRepository<DecisionFooterNote, Long> {
}