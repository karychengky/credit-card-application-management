package com.project.cardapplication.dto;

public record CountryInfoResponse(
        String countryCode,
        String countryName,
        String capitalCity,
        String region
) {
}