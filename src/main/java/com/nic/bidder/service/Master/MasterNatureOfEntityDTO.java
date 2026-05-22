package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterNatureOfEntityDTO {
    private Long id;
    private String entityName;
    private String code;
    private String description;
    private Boolean active;
}
