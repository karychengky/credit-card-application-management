package com.project.cardapplication.client;

import com.project.cardapplication.dto.CountryInfoResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@Component
public class CountryClient {

    private final RestClient restClient;

    public CountryClient(
            @Value("${external.country-api.base-url}")
            String baseUrl) {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    public CountryInfoResponse getCountryInfo(String countryCode) {

        JsonNode response;

        try {
            response = restClient.get()
                    .uri("/v2/country/{code}?format=json", countryCode)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(JsonNode.class);

        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Unable to retrieve external country information",
                    exception);
        }

        if (response == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Empty response from country API");
        }

        JsonNode country = response.at("/1/0");

        if (!countryCode.equalsIgnoreCase(
                country.path("iso2Code").asString(""))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Country information not available");
        }

        return new CountryInfoResponse(
                country.path("iso2Code").asString(""),
                country.path("name").asString(""),
                country.path("capitalCity").asString(""),
                country.path("region").path("value").asString("")
        );
    }
}