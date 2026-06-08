package com.nic.bidder.service.DTO.CoreDetails;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class IndicateActionResponse {

    private String applicationId;

    private Long indicateActionId;

    private String applicationUuid;

    private String applicationNo;

    private String message;
}