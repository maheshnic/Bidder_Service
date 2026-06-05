package com.nic.bidder.service.Entity.Application;
import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.Users;
import jakarta.persistence.*;
import lombok.Data;
import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;


@Entity
@Table(

    schema = "application",
    name = "partner_director_details"

)



@Data



public class PartnerDirectorDetails extends BaseEntity{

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

    @Column(name = "partner_director_name")
    private String partnerDirectorName;
}
