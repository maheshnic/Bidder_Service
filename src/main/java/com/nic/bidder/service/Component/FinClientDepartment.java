package com.nic.bidder.service.Component;

import com.nic.bidder.service.Department.BasicDetailsDTO;
import com.nic.bidder.service.Response.Response;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "EBG-Department", url = "${department.gateway.url}", path = "/api/v1/checker/public")
public interface FinClientDepartment {

    @PostMapping("ebg/enlistment/registration")
    Response<Object> enlistRegister(@RequestBody @Valid BasicDetailsDTO dto);
}
