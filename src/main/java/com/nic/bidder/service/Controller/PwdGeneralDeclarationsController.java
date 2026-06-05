package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsRequest;
import com.nic.bidder.service.DTO.CoreDetails.PwdGeneralDeclarationsResponse;
import com.nic.bidder.service.Service.PwdGeneralDeclarationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pwd-general-declarations")
@RequiredArgsConstructor
public class PwdGeneralDeclarationsController {

    private final PwdGeneralDeclarationsService service;

    @PostMapping
    public ResponseEntity<PwdGeneralDeclarationsResponse> save(
            @RequestBody PwdGeneralDeclarationsRequest request) {

        return ResponseEntity.ok(service.save(request));
    }

    @GetMapping("/{bidderId}")
    public ResponseEntity<PwdGeneralDeclarationsResponse> getByBidderId(
            @PathVariable Long bidderId) {

        return ResponseEntity.ok(
                service.getByBidderId(bidderId));
    }

}
