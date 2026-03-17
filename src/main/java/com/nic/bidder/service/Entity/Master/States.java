package com.nic.bidder.service.Entity.Master;

import com.nic.bidder.service.Entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "master_state", schema = "master")
public class States extends BaseEntity {

    @Column(name = "state_name")
    private String stateName;

    @Column(name = "state_code")
    private String stateCode;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "state_or_ut")
    private String stateOrUT;

    @Column(name = "lgd_code")
    private Long stateLgdCode;
}
