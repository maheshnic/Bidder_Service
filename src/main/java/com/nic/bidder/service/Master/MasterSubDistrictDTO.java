package com.nic.bidder.service.Master;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class MasterSubDistrictDTO {
    private Long id;
    private String subDistrictEnglishName;
    private Long subDistrictVersion;
    private Long subDistrictLgdCode;
    private Long districtLgdCode;
    private Boolean isActive;
}
