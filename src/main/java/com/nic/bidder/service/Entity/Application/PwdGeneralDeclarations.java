package com.nic.bidder.service.Entity.Application;
import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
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

    // @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    // private Users userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;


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
