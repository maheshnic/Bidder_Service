package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterStateDTO {
    private Long id;
    private String stateName;
    private String stateCode;
    private String stateOrUT;
    private Long lgdCode;
    private Boolean active;
}
