package com.nic.bidder.service.Controller;

import com.nic.bidder.service.DTO.CoreDetails.IndicateActionRequest;
import com.nic.bidder.service.DTO.CoreDetails.IndicateActionResponse;
import com.nic.bidder.service.Service.IndicateActionService;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/indicate-action")
@RequiredArgsConstructor
@Tag(name = "Indicate Action APIs")
public class IndicateActionController {

    private final IndicateActionService indicateActionService;

    @PostMapping("/save")
    public ResponseEntity<IndicateActionResponse> save(
            @RequestBody IndicateActionRequest request) {

        return ResponseEntity.ok(
                indicateActionService.saveIndicateAction(request));
    }
}