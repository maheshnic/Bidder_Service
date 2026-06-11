package com.nic.bidder.service.Component;

import com.nic.bidder.service.Master.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "MASTER-SERVICE", contextId = "MasterClient", path = "${app.api.feign-base-path}/master/public")
public interface FinClientMaster {

    @GetMapping("role/{role_id}")
    MasterRoleDTO getRoleId(@PathVariable("role_id") Long roleId);

    @GetMapping("state/{state_lgd}")
    MasterStateDTO getStateId(@PathVariable("state_lgd") Long stateLgdId);

    @GetMapping("{state_lgd}/district/{district_lgd}")
    MasterDistrictDTO getDistrictId(@PathVariable("state_lgd") Long stateLgdId,
                                    @PathVariable("district_lgd") Long districtLgdId);

    @GetMapping("location-type/{location_type_id}")
    MasterLocationType getLocationTypeById(@PathVariable Long location_type_id);

    @GetMapping("department/{identifier}")
    MasterDepartmentDTO getDepartmentId(@PathVariable Long identifier);

    @GetMapping("sub-district/{sub_district_lgd}")
    MasterSubDistrictDTO getSubDistrictId(@PathVariable("sub_district_lgd") Long subDistrictLgdId);

    @GetMapping("class/{classId}")
    MasterBidderClassDTO getClassById(@PathVariable Long classId);

    @GetMapping("nature-of-entity/{entityId}")
    MasterNatureOfEntityDTO getNatureOfEntityById(@PathVariable Long entityId);

    @GetMapping("applied-as/{appliedAsId}")
    MasterAppliedAsDTO getAppliedAsById(@PathVariable Long appliedAsId);

    @GetMapping("bank/{bankId}")
    MasterBankDTO getBankId(@PathVariable Long bankId);
}
