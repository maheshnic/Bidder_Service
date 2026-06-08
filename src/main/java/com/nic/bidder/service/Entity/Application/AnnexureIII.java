package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "annexure_iii", schema = "application")
@Tag(name = "Annexure III", description = "Entity representing Annexure III details for an application")

public class AnnexureIII extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "work_name")
    private String workName;

    @Column(name = "agreement_no")
    private String agreementNo;

    @Column(name = "agreement_date")
    private LocalDate agreementDate;

    @Column(name = "tendered_amount")
    private BigDecimal tenderedAmount;

    @Column(name = "completed_work_amount")
    private BigDecimal completedWorkAmount;

    @Column(name = "work_duration_months")
    private Integer workDurationMonths;

    @Column(name = "actual_completion_time_months")
    private Integer actualCompletionTimeMonths;

    @Column(name = "authority_details", columnDefinition = "TEXT")
    private String authorityDetails;

    @Column(name = "arbitration")
    private Boolean arbitration;

    @Column(name = "litigation")
    private Boolean litigation;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "stipulated_completion_date")
    private LocalDate stipulatedCompletionDate;

    @Column(name = "actual_completion_date")
    private LocalDate actualCompletionDate;

    @Column(name = "delay_reason", columnDefinition = "TEXT")
    private String delayReason;
}
