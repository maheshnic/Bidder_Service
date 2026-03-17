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
@Table(name = "master_district", schema = "master")
public class District extends BaseEntity {

    @Column(name = "district_name")
    private String districtName;

    @Column(name = "district_code")
    private String districtCode;

    @Column(name = "lgd_code")
    private Long districtLgdCode;

    @Column(name = "is_active")
    private boolean isActive;

    @Column(name = "state_lgd_code")
    private Long stateLgdCode;
}
