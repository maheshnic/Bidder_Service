package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.Payload.MachineryToolsPlantRequest;
import com.nic.bidder.service.Service.MachineryToolsPlantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/machinery-tools-plant")
@RequiredArgsConstructor
public class MachineryToolsPlantController {

    private final MachineryToolsPlantService service;

    @PostMapping
    public ResponseEntity<?> save(
            @RequestBody MachineryToolsPlantRequest request) {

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
