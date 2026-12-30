package com.project.cardapplication.service;

import com.project.cardapplication.client.CountryClient;
import com.project.cardapplication.dto.ApplicationResponse;
import com.project.cardapplication.dto.ApplicationCountryResponse;
import com.project.cardapplication.dto.CountryInfoResponse;
import org.springframework.stereotype.Service;

@Service
public class ApplicationCountryService {

    private final CreditCardApplicationService applicationService;
    private final CountryClient countryClient;

    public ApplicationCountryService(
            CreditCardApplicationService applicationService,
            CountryClient countryClient) {

        this.applicationService = applicationService;
        this.countryClient = countryClient;
    }

    public ApplicationCountryResponse getApplicationCountry(Long id) {

        ApplicationResponse application =
                applicationService.getApplication(id);

        CountryInfoResponse country =
                countryClient.getCountryInfo(application.countryCode());

        return new ApplicationCountryResponse(
                application.id(),
                country
        );
    }
}