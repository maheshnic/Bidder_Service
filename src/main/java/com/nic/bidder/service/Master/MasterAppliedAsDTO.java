package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterAppliedAsDTO {
    private Long id;
    private String appliedAS;
    private String code;
    private String description;
    private Boolean active;
}
