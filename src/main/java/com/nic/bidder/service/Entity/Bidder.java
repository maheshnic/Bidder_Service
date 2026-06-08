package com.nic.bidder.service.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
@Table(name = "bidder_details", schema = "public")
public class Bidder extends BaseEntity {

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "bidder_uuid", nullable = false, unique = true)
    private String bidderUuid;

    @Column(name = "state_lgd", nullable = false)
    private Long stateLgdCode;

    @Column(name = "district_lgd", nullable = false)
    private Long districtLgdCode;
}
