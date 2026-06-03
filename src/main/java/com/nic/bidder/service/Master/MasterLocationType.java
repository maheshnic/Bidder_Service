package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterLocationType {
    private Long id;
    private String locationTypeName;
    private String locationTypeCode;
    private String description;
    private Boolean isActive;
}
