package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIRequest;
import com.nic.bidder.service.DTO.CoreDetails.AnnexureIIIResponse;
import com.nic.bidder.service.Service.AnnexureIIIService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/annexure-iii")
@RequiredArgsConstructor
public class AnnexureIIIController {

    private final AnnexureIIIService service;

    @PostMapping
    public ResponseEntity<AnnexureIIIResponse> save(
            @RequestBody AnnexureIIIRequest request) {

        return ResponseEntity.ok(service.save(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnnexureIIIResponse> getById(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping("/bidder/{bidderId}")
    public ResponseEntity<List<AnnexureIIIResponse>> getByBidderId(
            @PathVariable Long bidderId) {

        return ResponseEntity.ok(service.getByBidderId(bidderId));
    }

}
