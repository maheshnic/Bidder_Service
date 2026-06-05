package com.nic.bidder.service.Entity.Application;
import jakarta.persistence.*;
import lombok.Data;



@Entity
@Table(

    schema = "application",
    name = "partner_director_details"

)
@Data
public class PartnerDirectorDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "application_id")
    private Long applicationId;

    @Column(name = "application_uuid")
    private String applicationUuid;

    @Column(name = "application_no")
    private String applicationNo;

    @Column(name = "partner_director_name")
    private String partnerDirectorName;
}
