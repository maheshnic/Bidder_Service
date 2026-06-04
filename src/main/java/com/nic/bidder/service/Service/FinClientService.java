package com.nic.bidder.service.Service;

import com.nic.bidder.service.Master.*;

public interface FinClientService {

    MasterRoleDTO role(Long roleId);
    MasterStateDTO stateLgd(Long stateLgd);
    MasterDistrictDTO districtLgd(Long stateLgdCode, Long districtLgdCode);
    MasterDepartmentDTO departmentId(Long identifier);
    MasterSubDistrictDTO subDistrictLgd(Long subDistrictLgdId);
    MasterLocationType getLocationTypeById(Long location_type_id);
    MasterBidderClassDTO getClassById(Long classId);
    MasterAppliedAsDTO getAppliedAsById(Long appliedAsId);
    MasterNatureOfEntityDTO getNatureOfEntityById(Long entityId);
    MasterBankDTO getBankId(Long bankId);
}
