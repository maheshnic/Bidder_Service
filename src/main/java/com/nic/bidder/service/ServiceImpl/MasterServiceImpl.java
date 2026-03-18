package com.nic.bidder.service.ServiceImpl;

import com.nic.bidder.service.Entity.Master.District;
import com.nic.bidder.service.Entity.Master.Roles;
import com.nic.bidder.service.Entity.Master.States;
import com.nic.bidder.service.Repository.Master.DistrictRepository;
import com.nic.bidder.service.Repository.Master.RolesRepository;
import com.nic.bidder.service.Repository.Master.StatesRepository;
import com.nic.bidder.service.Service.MasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterServiceImpl implements MasterService {

    private final RolesRepository roleRepository;
    private final StatesRepository statesRepository;
    private final DistrictRepository districtRepository;

    @Override
    public List<Roles> getAllRoles() {
        return this.roleRepository.findByIsActiveTrueAndIdInOrderByPriorityAsc();
    }

    @Override
    public List<States> getAllStates() {
        return this.statesRepository.findAll();
    }

    @Override
    public List<District> getDistrictList(Long state_lgd) {
        return this.districtRepository.findByStateLgdCode(state_lgd);
    }
}
