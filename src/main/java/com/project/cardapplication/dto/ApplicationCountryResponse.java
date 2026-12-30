package com.project.cardapplication.dto;

public record ApplicationCountryResponse(
        Long applicationId,
        CountryInfoResponse country
) {
}