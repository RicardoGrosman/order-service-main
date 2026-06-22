package com.delivery.pricingservice.controller;

import com.delivery.pricingservice.dto.PricingRequest;
import com.delivery.pricingservice.dto.PricingResponse;
import com.delivery.pricingservice.service.PricingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/calcular")
    public ResponseEntity<PricingResponse> calcular(@Valid @RequestBody PricingRequest request) {
        return ResponseEntity.ok(pricingService.calcular(request));
    }
}