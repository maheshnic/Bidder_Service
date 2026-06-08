package com.nic.bidder.service.DTO.CoreDetails;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OfficeAddressDTO {
    private Long stateLgdCode;
    private Long districtLgdCode;
    private Long subDistrictLgdCode;
    private Long locationType;
    private String block;
    private String municipalityCorporation;
    private String municipality;
    private String nagarPanchayat;
    private String adcBlock;
    private String villageCouncil;
    private String ward;
    private String gramPanchayat;
    private String habitatAreaHouse;
    private String policeStation;
    private String postOffice;
    private String townVillageWard;
    private String flatStreetArea;
    private String pinCode;
    private boolean isAddressSame;
    private String headOfficeAddress;
}
