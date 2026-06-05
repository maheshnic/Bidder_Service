package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
@Table(
        schema = "application",
        name = "pwd_banker_details"
)
public class PwdBankerDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @Column(name = "application_id")
    private Long applicationId;

    @Column(name = "application_uuid")
    private String applicationUuid;

    @Column(name = "application_no")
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
