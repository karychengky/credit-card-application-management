package com.project.cardapplication.dto;

import com.project.cardapplication.enums.CardType;
import jakarta.validation.constraints.*;

public record CreateApplicationRequest(

        @NotBlank
        @Size(max = 100)
        String applicantName,

        @NotBlank
        @Pattern(regexp = "[A-Z]{2}")
        String countryCode,

        @NotNull
        CardType cardType

) {
}