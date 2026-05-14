package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterDistrictDTO {
    private Long id;
    private String districtName;
    private String districtCode;
    private Long lgdCode;
    private Long stateLgdCode;
    private Boolean active;
}
