package com.nic.bidder.service.DTO.EBGInitiate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderEntryDTO {
    @NotBlank(message = "Vendor code is required")
    private String vendorCode;
    @NotBlank(message = "Order type is required")
    private String orderType;
    @NotBlank(message = "Order reference is required")
    private String orderReference;
    @NotBlank(message = "Tender ID is required")
    private String tenderId;
    @NotNull(message = "Tender date is required")
    private LocalDate tenderDate;
    private String LoILoA;
    private String LoILoAReference;
    private LocalDate LoILoADate;
    private Long natureOfEntity;
    @NotNull(message = "Guarantee amount is required")
    private String bgAmount;
    private String guaranteeAmountWord;
    private String businessUnitCode;
    private String relationship;
    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;
    private LocalDate claimExpiryDate;
}
