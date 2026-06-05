package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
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

    @Column(name = "user_id", nullable = false)
    private Long userId;

    private String workName;

    private String agreementNo;

    private LocalDate agreementDate;

    private LocalDate startDate;

    private LocalDate stipulatedCompletionDate;

    private String reasonsForDelay;

    private BigDecimal tenderAmount;

    private BigDecimal totalAmountPaid;

    private Integer percentageProgress;

    @Column(length = 2000)
    private String authorityDetails;

    private LocalDate targetCompletionDate;
}
