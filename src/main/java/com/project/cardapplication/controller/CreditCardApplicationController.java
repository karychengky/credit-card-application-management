package com.project.cardapplication.controller;

import com.project.cardapplication.dto.*;
import com.project.cardapplication.service.ApplicationCountryService;
import com.project.cardapplication.service.CreditCardApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
public class CreditCardApplicationController {

    private final CreditCardApplicationService service;
    private final ApplicationCountryService countryService;

    public CreditCardApplicationController(
            CreditCardApplicationService service,
            ApplicationCountryService countryService) {

        this.service = service;
        this.countryService = countryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse createApplication(
            @Valid @RequestBody CreateApplicationRequest request) {

        return service.createApplication(request);
    }

    @GetMapping("/{id}")
    public ApplicationResponse getApplication(
            @PathVariable("id") Long id) {

        return service.getApplication(id);
    }

    @GetMapping
    public ApplicationPageResponse getApplications(
            @RequestParam(name = "page", defaultValue = "0") int page) {

        return service.getApplications(page);
    }

    @GetMapping("/{id}/country")
    public ApplicationCountryResponse getApplicationCountry(
            @PathVariable("id") Long id) {

        return countryService.getApplicationCountry(id);
    }

    @PutMapping("/{id}/status")
    public ApplicationResponse updateStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {

        return service.updateStatus(id, request);
    }
}