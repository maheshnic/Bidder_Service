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
@Table(name = "master_role", schema = "master")
public class Roles extends BaseEntity {

    @Column(name = "role_name", nullable = false, unique = true)
    private String name;

    @Column(name = "role_description")
    private String roleDescription;

    @Column(name = "priority")
    private Integer priority;

    @Column(name = "role_active", nullable = false)
    private boolean isActive;
}
