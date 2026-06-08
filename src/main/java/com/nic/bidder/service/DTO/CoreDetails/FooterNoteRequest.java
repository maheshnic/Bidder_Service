package com.nic.bidder.service.DTO.CoreDetails;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class FooterNoteRequest {

    @NotBlank(message = "Application ID is required")
    private String applicationId;

    
    private String enlistmentAuthorityAndAddress;

    private String enlistmentNo;

    private String partnerOrDirectorName;
}