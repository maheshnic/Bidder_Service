package com.nic.bidder.service.DTO.CoreDetails;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class DecisionSectionRequest {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    private String applicationUuid;

    @NotBlank(message = "Action is required")
    @Pattern(regexp = "Reject|Deliver", message = "Action must be either Reject or Deliver")
    private String action;

    private String remarks;

    @NotNull(message = "Footer note selection is required")
    private Boolean addFooterNote;

    @Valid
    private FooterNoteRequest footerNote;
}