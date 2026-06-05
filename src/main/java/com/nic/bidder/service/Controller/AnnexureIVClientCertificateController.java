package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.Payload.AnnexureIVClientCertificateRequest;
import com.nic.bidder.service.Service.AnnexureIVClientCertificateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/annexure-iv-client-certificate")
@RequiredArgsConstructor
public class AnnexureIVClientCertificateController {

    private final AnnexureIVClientCertificateService service;

    @PostMapping
    public ResponseEntity<?> save(
            @RequestBody AnnexureIVClientCertificateRequest request) {

        return ResponseEntity.ok(
                service.save(request));
    }

    @GetMapping("/{bidderId}")
    public ResponseEntity<?> getByBidderId(
            @PathVariable Long bidderId) {

        return ResponseEntity.ok(
                service.getByBidderId(bidderId));
    }

}
