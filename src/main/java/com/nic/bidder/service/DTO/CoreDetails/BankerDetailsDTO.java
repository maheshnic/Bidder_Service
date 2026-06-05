package com.nic.bidder.service.DTO.CoreDetails;

import lombok.Data;

@Data
public class BankerDetailsDTO {

    private Long id;

    private Long applicationId;

    private String applicationUuid;

    private String applicationNo;

    private String bankerName;

    private String email;

    private String fullAddress;

    private String mobileNumber;
}