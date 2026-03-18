package com.nic.bidder.service.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bidder_profile", schema = "public")
public class Bidder extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "bidder_uuid", nullable = false, unique = true)
    private String bidderUuid;

    @Column(name = "state_lgd", nullable = false)
    private Long stateLgdCode;

    @Column(name = "district_lgd", nullable = false)
    private Long districtLgdCode;

    @Column(name = "pin_code")
    private String pinCode;

    @Column(name = "street_name")
    private String streetName;

    @Column(name = "locality")
    private String locality;

    @Column(name = "cityname")
    private String cityName;

    @Column(name = "landmark")
    private String landmark;

    @Column(name = "profile_update", nullable = false)
    private Boolean profileUpdate = Boolean.FALSE;
}
