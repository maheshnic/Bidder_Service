package com.nic.bidder.service.Service;

import com.nic.bidder.service.DTO.CoreDetails.OfficeAddressDTO;
import com.nic.bidder.service.Entity.OfficeAddressFields;
import com.nic.bidder.service.Response.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface CommonOfficeAddressService {

    void normalizeOfficeAddress(OfficeAddressDTO officeAddressDTO, boolean outsideTripura);

    ResponseEntity<ApiResponse<Object>> validateOfficeAddress(OfficeAddressDTO officeAddressDTO, boolean outsideTripura);

    void populateOfficeAddressFields(OfficeAddressFields target, OfficeAddressDTO officeAddressDTO, boolean outsideTripura);
}
