package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "decision_footer_note", schema = "application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DecisionFooterNote extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "enlistment_authority_and_address", columnDefinition = "TEXT")
    private String enlistmentAuthorityAndAddress;

    @Column(name = "enlistment_no")
    private String enlistmentNo;

    @Column(name = "partner_or_director_name")
    private String partnerOrDirectorName;
}