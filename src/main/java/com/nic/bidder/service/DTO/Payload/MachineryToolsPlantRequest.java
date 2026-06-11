package com.nic.bidder.service.DTO.Payload;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MachineryToolsPlantRequest {

    private Long applicationId;

    private String applicationUuid;

    private String machineryName;

    private LocalDate purchaseDate;

    private Integer quantity;

    private String remarks;
}