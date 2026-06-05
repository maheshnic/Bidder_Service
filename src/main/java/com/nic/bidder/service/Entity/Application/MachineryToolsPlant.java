package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "machinery_tools_plant", schema = "application")
public class MachineryToolsPlant extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "machinery_name")
    private String machineryName;

    @Column(name = "purchase_date")
    private LocalDate purchaseDate;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;
}
