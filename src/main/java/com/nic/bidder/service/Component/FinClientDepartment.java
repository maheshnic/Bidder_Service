package com.nic.bidder.service.Component;

import com.nic.bidder.service.Department.BasicDetailsDTO;
import com.nic.bidder.service.Response.Response;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "DEPARTMENT-SERVICE", contextId = "DepartmentClient", path = "${app.api.feign-base-path}/department/public")
public interface FinClientDepartment {

    @PostMapping("ebg/enlistment/registration")
    Response<Object> enlistRegister(@RequestBody @Valid BasicDetailsDTO dto);
}
