package com.nic.bidder.service.DTO.CoreDetails;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IndicateActionRequest {

    private String applicationId;

    // private String applicationUuid;

    // private String applicationNo;

    private String action;

    private String recommendation;

    private String remarks;

    private String inspectionReportDocument;
}