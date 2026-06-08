package com.nic.bidder.service.DTO.Enlistment;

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
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GetBankDetailsDTO {
    private Long bankId;
    private String bankName;
    private String accountNumber;
    private String ifscCode;
    private String bankBranchName;
    private String accountHolderName;
}
