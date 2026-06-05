package com.nic.bidder.service.DTO.Enlistment;

import com.nic.bidder.service.DTO.CoreDetails.OfficeAddressDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OfficeAddressExtendDTO extends OfficeAddressDTO {
    private String stateName;
    private String districtName;
    private String subDistrictName;
    private String locationTypeName;
}
