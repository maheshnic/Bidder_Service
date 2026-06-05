package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(schema = "application", name = "pwd_banker_details")
public class PwdBankerDetails extends BaseEntity{

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "banker_name")
    private String bankerName;

    @Column(name = "email")
    private String email;

    @Column(name = "full_address")
    private String fullAddress;

    @Column(name = "mobile_number")
    private String mobileNumber;
}
