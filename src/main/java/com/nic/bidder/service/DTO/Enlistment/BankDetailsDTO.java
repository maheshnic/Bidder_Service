package com.nic.bidder.service.DTO.Enlistment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BankDetailsDTO {
    @NotNull(message = "Bank is required")
    private Long bankId;

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotBlank(message = "Confirm account number is required")
    private String confirmAccountNumber;

    @NotBlank(message = "IFSC code is required")
    private String ifscCode;

    @NotBlank(message = "Bank branch name is required")
    private String bankBranchName;

    @NotBlank(message = "Account holder name is required")
    private String accountHolderName;
}
