package com.nic.bidder.service.DTO.CoreDetails;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PowerOfAttorneyDTO {

    private String powerOfAttorneyName;

    private String liabilities;

    private String registrationNumber;

    private String nationality;
}
