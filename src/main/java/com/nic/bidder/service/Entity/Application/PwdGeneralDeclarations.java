package com.nic.bidder.service.Entity.Application;
import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pwd_general_declarations", schema = "application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PwdGeneralDeclarations extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "already_enlisted_with_pwd")
    private Boolean alreadyEnlistedWithPwd;

    @Column(name = "near_relative_working_in_pwd")
    private Boolean nearRelativeWorkingInPwd;

    @Column(name = "total_technical_staff")
    private Integer totalTechnicalStaff;

    @Column(name = "graduate_engineers")
    private Integer graduateEngineers;

    @Column(name = "diploma_engineers")
    private Integer diplomaEngineers;
}
