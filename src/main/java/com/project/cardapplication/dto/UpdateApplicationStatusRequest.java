package com.project.cardapplication.dto;

import com.project.cardapplication.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateApplicationStatusRequest(

        @NotNull
        ApplicationStatus status

) {
}