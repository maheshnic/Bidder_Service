package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterRoleDTO {
    private Long id;
    private String name;
    private String roleDescription;
    private Integer priority;
    private Boolean active;
}
