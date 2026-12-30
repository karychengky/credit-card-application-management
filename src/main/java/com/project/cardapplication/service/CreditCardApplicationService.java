package com.project.cardapplication.service;

import com.project.cardapplication.dto.*;
import com.project.cardapplication.entity.CreditCardApplication;
import com.project.cardapplication.enums.ApplicationStatus;
import com.project.cardapplication.repository.CreditCardApplicationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CreditCardApplicationService {

    private final CreditCardApplicationRepository repository;

    public CreditCardApplicationService(CreditCardApplicationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ApplicationResponse createApplication(CreateApplicationRequest request) {

        CreditCardApplication application =
                new CreditCardApplication(
                        request.applicantName().trim(),
                        request.countryCode(),
                        request.cardType()
                );

        return ApplicationResponse.fromEntity(
                repository.saveAndFlush(application));
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(Long id) {

        return ApplicationResponse.fromEntity(findApplication(id));
    }

    @Transactional
    public ApplicationResponse updateStatus(
            Long id,
            UpdateApplicationStatusRequest request) {

        CreditCardApplication application = findApplication(id);

        ApplicationStatus currentStatus = application.getStatus();
        ApplicationStatus newStatus = request.status();

        if (currentStatus == newStatus) {
            return ApplicationResponse.fromEntity(application);
        }

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid application status transition");
        }

        application.setStatus(newStatus);
        repository.flush();

        return ApplicationResponse.fromEntity(application);
    }

    private CreditCardApplication findApplication(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found: " + id));
    }

    private boolean isValidTransition(
            ApplicationStatus current,
            ApplicationStatus next) {

        return switch (current) {
            case PENDING_VERIFICATION ->
                    next == ApplicationStatus.PENDING_APPROVAL;

            case PENDING_APPROVAL ->
                    next == ApplicationStatus.APPROVED ||
                            next == ApplicationStatus.REJECTED;

            case APPROVED, REJECTED -> false;
        };
    }

    private static final int PAGE_SIZE = 10;

    @Transactional(readOnly = true)
    public ApplicationPageResponse getApplications(int page) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page number cannot be negative");
        }

        PageRequest pageRequest = PageRequest.of(
                page, PAGE_SIZE, Sort.by("id").ascending());

        Page<ApplicationResponse> result =
                repository.findAll(pageRequest)
                        .map(ApplicationResponse::fromEntity);

        return new ApplicationPageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
    }
}