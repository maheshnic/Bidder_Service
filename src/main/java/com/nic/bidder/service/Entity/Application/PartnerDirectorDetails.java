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
    private Long id;

    private Long applicationId;
    private String applicationUuid;
    private String applicationNo;
    private String partnerDirectorName;
}
