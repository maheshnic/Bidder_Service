package com.nic.bidder.service.Entity.Application;

import com.nic.bidder.service.Entity.BaseEntity;
import com.nic.bidder.service.Entity.OfficeAddressFields;
import com.nic.bidder.service.Entity.Users;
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
@Table(name = "office_address_details", schema = "application")
public class OfficeAddressDetails extends BaseEntity implements OfficeAddressFields {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    private Users userId;

    @Column(name = "user_uuid", nullable = false)
    private String userUuid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", referencedColumnName = "id", nullable = false)
    private ApplicationCoreDetails applicationId;

    @Column(name = "application_uuid", nullable = false)
    private String applicationUuid;

    @Column(name = "application_no", nullable = false)
    private String applicationNo;

    @Column(name = "state_lgd", nullable = false)
    private Long stateLgd;

    @Column(name = "state_name", nullable = false)
    private String stateName;

    @Column(name = "district_lgd", nullable = false)
    private Long districtLgd;

    @Column(name = "district_name", nullable = false)
    private String districtName;

    @Column(name = "sub_division_id", nullable = false)
    private Long subDivisionId;

    @Column(name = "sub_division_name", nullable = false)
    private String subDivisionName;

    @Column(name = "location_type")
    private Long locationType;

    @Column(name = "location_type_name")
    private String locationTypeName;

    @Column(name = "police_station_id")
    private Long policeStationId;

    @Column(name = "police_station_name")
    private String policeStationName;

    @Column(name = "post_office_id")
    private Long postOfficeId;

    @Column(name = "post_office_name")
    private String postOfficeName;

    @Column(name = "pin_code", length = 20)
    private String pinCode;

    @Column(name = "is_head_office_same_as_regd_office")
    private Boolean isHeadOfficeSameAsRegdOffice = Boolean.FALSE;

    @Column(name = "head_office_address", columnDefinition = "TEXT")
    private String headOfficeAddress;

    @Column(name = "block_id")
    private Long blockId;

    @Column(name = "block_name")
    private String blockName;

    @Column(name = "gram_panchayat_id")
    private Long gramPanchayatId;

    @Column(name = "gram_panchayat_name")
    private String gramPanchayatName;

    @Column(name = "habitation")
    private String habitation;

    @Column(name = "municipal_corporation_id")
    private Long municipalCorporationId;

    @Column(name = "municipal_corporation_name")
    private String municipalCorporationName;

    @Column(name = "municipality_id")
    private Long municipalityId;

    @Column(name = "municipality_name")
    private String municipalityName;

    @Column(name = "nagar_panchayat_id")
    private Long nagarPanchayatId;

    @Column(name = "nagar_panchayat_name")
    private String nagarPanchayatName;

    @Column(name = "adc_block_id")
    private Long adcBlockId;

    @Column(name = "adc_block_name")
    private String adcBlockName;

    @Column(name = "village_council_id")
    private Long villageCouncilId;

    @Column(name = "village_council_name")
    private String villageCouncilName;

    @Column(name = "ward_id")
    private Long wardId;

    @Column(name = "ward_name")
    private String wardName;

    @Column(name = "area_name_house_no")
    private String areaNameHouseNo;

    @Column(name = "town_village_ward_no")
    private String townVillageWardNo;

    @Column(name = "flat_no_street_no")
    private String flatNoStreetNo;
}
