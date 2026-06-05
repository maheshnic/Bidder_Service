package com.nic.bidder.service.Entity.Application;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "machinery_tools_plant",
        schema = "application"
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MachineryToolsPlant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bidderId;

    private String machineryName;

    private LocalDate purchaseDate;

    private Integer quantity;

    @Column(length = 1000)
    private String remarks;
}