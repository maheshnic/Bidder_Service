package com.nic.bidder.service.Component;

import com.nic.bidder.service.Document.EBGChallanDTO;
import com.nic.bidder.service.Document.GetEBGChallanDTO;
import com.nic.bidder.service.Document.GetImageDTO;
import com.nic.bidder.service.Document.ImageDTO;
import com.nic.bidder.service.Response.Response;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "DOCUMENT-SERVICE",contextId = "DocumentClient", path = "${app.api.feign-base-path}/document/public")
public interface FinClientDocument {

    @PostMapping("upload")
    Response<Object> uploadDocument(@RequestBody @Valid ImageDTO dto);

    @PostMapping("get-document")
    Response<Object> getDocument(@RequestBody @Valid GetImageDTO dto);

    @PostMapping("upload-challan-doc")
    Response<Object> uploadEBGChallanDoc(@RequestBody @Valid EBGChallanDTO dto);

    @PostMapping("get-challan-doc")
    Response<Object> getEBGChallanDoc(@RequestBody @Valid GetEBGChallanDTO dto);
}
