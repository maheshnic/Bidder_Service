package com.nic.bidder.service.Service;

import com.nic.bidder.service.Master.*;

public interface FinClientService {

    MasterRoleDTO role(Long roleId);
    MasterStateDTO stateLgd(Long stateLgd);
    MasterDistrictDTO districtLgd(Long stateLgdCode, Long districtLgdCode);
    MasterDepartmentDTO departmentId(Long identifier);
    MasterSubDistrictDTO subDistrictLgd(Long subDistrictLgdId);
}
