package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "annexure_iii_work_not_completed", schema = "application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder





public class AnnexureIIIWorkNotCompleted extends BaseEntity {

    // @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    // private Users userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;


    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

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

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "stipulated_completion_date")
    private LocalDate stipulatedCompletionDate;

    @Column(name = "reasons_for_delay")
    private String reasonsForDelay;

    @Column(name = "tender_amount")
    private BigDecimal tenderAmount;

    @Column(name = "total_amount_paid")
    private BigDecimal totalAmountPaid;

    @Column(name = "percentage_progress")
    private Integer percentageProgress;

    @Column(name = "authority_details", columnDefinition = "TEXT")
    private String authorityDetails;

    @Column(name = "target_completion_date")
    private LocalDate targetCompletionDate;
}
