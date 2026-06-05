package com.nic.bidder.service.DTO.Payload;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MachineryToolsPlantRequest {

    private Long bidderId;

    private String machineryName;

    private LocalDate purchaseDate;

    private Integer quantity;

    private String remarks;
}