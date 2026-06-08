package com.nic.bidder.service.DTO.CoreDetails;

import lombok.Data;

@Data
public class BankerDetailsDTO {

    private String applicationId;

    private String bankerName;

    private String email;

    private String fullAddress;

    private String mobileNumber;
}