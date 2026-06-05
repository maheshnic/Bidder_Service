package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "power_of_attorney_details", schema = "application")
public class PowerOfAttorneyDetails extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "attorney_holder_name")
    private String attorneyHolderName;

    @Column(name = "liabilities", columnDefinition = "TEXT")
    private String liabilities;

    @Column(name = "registration_no", length = 100)
    private String registrationNo;

    @Column(name = "nationality_id")
    private Long nationalityId;

    @Column(name = "nationality_name", length = 100)
    private String nationalityName;
}
