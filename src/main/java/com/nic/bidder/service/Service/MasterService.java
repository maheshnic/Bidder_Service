package com.nic.bidder.service.Service;

import com.nic.bidder.service.Entity.Master.District;
import com.nic.bidder.service.Entity.Master.Roles;
import com.nic.bidder.service.Entity.Master.States;

import java.util.List;

public interface MasterService {

    List<Roles> getAllRoles();

    List<States> getAllStates();

    List<District> getDistrictList(Long state_lgd);
}
