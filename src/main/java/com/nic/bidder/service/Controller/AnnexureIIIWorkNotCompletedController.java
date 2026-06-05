package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.Payload.AnnexureIIIWorkNotCompletedRequest;
import com.nic.bidder.service.Service.AnnexureIIIWorkNotCompletedService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/annexure-iii-work-not-completed")
@RequiredArgsConstructor
public class AnnexureIIIWorkNotCompletedController {

    private final AnnexureIIIWorkNotCompletedService service;

    @PostMapping
    public ResponseEntity<?> save(
            @RequestBody AnnexureIIIWorkNotCompletedRequest request) {

        return ResponseEntity.ok(service.save(request));
    }

    @GetMapping("/{bidderId}")
    public ResponseEntity<?> getByBidderId(
            @PathVariable Long bidderId) {

        return ResponseEntity.ok(
                service.getByBidderId(bidderId));
    }

}
