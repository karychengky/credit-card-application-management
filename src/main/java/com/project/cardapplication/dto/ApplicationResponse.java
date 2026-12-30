package com.project.cardapplication.dto;

import com.project.cardapplication.entity.CreditCardApplication;
import com.project.cardapplication.enums.ApplicationStatus;
import com.project.cardapplication.enums.CardType;

import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        String applicantName,
        String countryCode,
        CardType cardType,
        ApplicationStatus status,
        LocalDateTime creationTimestamp,
        LocalDateTime updateTimestamp
) {

    public static ApplicationResponse fromEntity(CreditCardApplication application) {

        return new ApplicationResponse(
                application.getId(),
                application.getApplicantName(),
                application.getCountryCode(),
                application.getCardType(),
                application.getStatus(),
                application.getCreationTimestamp(),
                application.getUpdateTimestamp()
        );
    }
}