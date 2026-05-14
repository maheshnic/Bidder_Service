package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Component.FinClientMaster;
import com.nic.bidder.service.Exception.BadRequestException;
import com.nic.bidder.service.Exception.ResourceNotFoundException;
import com.nic.bidder.service.Master.*;
import com.nic.bidder.service.Service.FinClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinClientServiceImpl implements FinClientService {

    private final FinClientMaster finClientMaster;

    @Override
    public MasterRoleDTO role(Long roleId) {
        if (roleId == null) {
            throw new BadRequestException("Role Id is required");
        }
        MasterRoleDTO role = finClientMaster.getRoleId(roleId);
        if (role == null) {
            throw new ResourceNotFoundException("Role not found");
        }
        return role;
    }

    @Override
    public MasterStateDTO stateLgd(Long stateLgd) {
        if (stateLgd == null) {
            throw new BadRequestException("State Lgd is required");
        }
        MasterStateDTO stateLgdCode = finClientMaster.getStateId(stateLgd);
        if (stateLgdCode == null) {
            throw new ResourceNotFoundException("State not found");
        }
        return stateLgdCode;
    }

    @Override
    public MasterDistrictDTO districtLgd(Long stateLgdCode, Long districtLgdCode) {
        if (districtLgdCode == null || stateLgdCode == null) {
            throw new BadRequestException("District Lgd is required");
        }
        MasterDistrictDTO districtLgd = finClientMaster.getDistrictId(stateLgdCode, districtLgdCode);
        if (districtLgd == null) {
            throw new ResourceNotFoundException("District not found");
        }
        return districtLgd;
    }

    @Override
    public MasterDepartmentDTO departmentId(Long departmentId) {
        if (departmentId == null) {
            throw new BadRequestException("Department Id is required");
        }
        MasterDepartmentDTO departmentMaster = finClientMaster.getDepartmentId(departmentId);
        if (departmentMaster == null) {
            throw new ResourceNotFoundException("Department not found");
        }
        return departmentMaster;
    }

    @Override
    public MasterSubDistrictDTO subDistrictLgd(Long subDistrictLgdCode) {
        if (subDistrictLgdCode == null) {
            throw new BadRequestException("Sub District Lgd is required");
        }
        MasterSubDistrictDTO subDistrictLgd = finClientMaster.getSubDistrictId(subDistrictLgdCode);
        if (subDistrictLgd == null) {
            throw new ResourceNotFoundException("Sub District not found");
        }
        return subDistrictLgd;
    }
}
