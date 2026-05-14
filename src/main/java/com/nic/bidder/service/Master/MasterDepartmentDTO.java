package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterDepartmentDTO {
    private Long id;
    private String name;
    private String code;
    private MasterMinistryDTO ministryId;
    private Boolean active;
}