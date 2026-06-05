package com.nic.bidder.service.Entity.Application;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pwd_general_declarations", schema = "application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PwdGeneralDeclarations {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bidderId;

    private Boolean alreadyEnlistedWithPwd;

    private Boolean nearRelativeWorkingInPwd;

    private Integer totalTechnicalStaff;

    private Integer graduateEngineers;

    private Integer diplomaEngineers;
}
