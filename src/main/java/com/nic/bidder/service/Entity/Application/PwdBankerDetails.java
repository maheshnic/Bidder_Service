package com.nic.bidder.service.Entity.Application;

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
    private Long id;

    private Long applicationId;

    private String applicationUuid;

    private String applicationNo;

    private String bankerName;

    private String email;

    private String fullAddress;

    private String mobileNumber;
}