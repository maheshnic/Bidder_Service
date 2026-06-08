package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "indicate_action", schema = "application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IndicateAction extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "recommendation", nullable = false)
    private String recommendation;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "inspection_report_document")
    private String inspectionReportDocument;
}