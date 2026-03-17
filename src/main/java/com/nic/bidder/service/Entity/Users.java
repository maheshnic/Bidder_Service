package com.nic.bidder.service.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.nic.bidder.service.Entity.Master.Roles;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users", schema = "public")
public class Users extends BaseEntity {

    @Column(name = "user_id", nullable = false, updatable = false, unique = true)
    private String userId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "middle_name")
    private String middleName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "email_address", unique = true, nullable = false)
    private String emailAddress;

    @ManyToOne
    @JoinColumn(name = "role_id", referencedColumnName = "id", nullable = false)
    private Roles roleId;

    @JsonIgnore
    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "contact_number", unique = true, nullable = false)
    private String contactNumber;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = Boolean.TRUE;

    @Column(name = "user_name", nullable = false, unique = true)
    private String username;

    @JsonIgnore
    @Column(name = "password_changed_at", updatable = false)
    private LocalDateTime passwordChangedAt;

    @JsonIgnore
    @Column(name = "password_expires_at", updatable = false)
    private LocalDateTime passwordExpiresAt;
}
