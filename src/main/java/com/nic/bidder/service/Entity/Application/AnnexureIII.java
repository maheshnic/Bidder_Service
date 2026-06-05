package com.nic.bidder.service.Entity.Application;


import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "annexure_iii", schema = "application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnnexureIII extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    private String workName;

    private String agreementNo;

    private LocalDate agreementDate;

    private BigDecimal tenderedAmount;

    private BigDecimal completedWorkAmount;

    private Integer workDurationMonths;

    private Integer actualCompletionTimeMonths;

    @Column(length = 2000)
    private String authorityDetails;

    private Boolean arbitration;

    private Boolean litigation;

    private LocalDate startDate;

    private LocalDate stipulatedCompletionDate;

    private LocalDate actualCompletionDate;

    @Column(length = 1000)
    private String delayReason;
}
