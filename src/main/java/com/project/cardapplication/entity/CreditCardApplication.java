package com.project.cardapplication.entity;

import com.project.cardapplication.enums.ApplicationStatus;
import com.project.cardapplication.enums.CardType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

@Entity
@Table(name = "credit_card_applications", schema = "dbo")
public class CreditCardApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "applicant_name", nullable = false, length = 100)
    private String applicantName;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type", nullable = false, length = 20)
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status =
            ApplicationStatus.PENDING_VERIFICATION;

    @Column(name = "creation_timestamp", nullable = false, updatable = false)
    private LocalDateTime creationTimestamp;

    @Column(name = "update_timestamp", nullable = false)
    private LocalDateTime updateTimestamp;

    private static final ZoneId MALAYSIA_ZONE =
            ZoneId.of("Asia/Kuala_Lumpur");

    protected CreditCardApplication() {
    }

    public CreditCardApplication(
            String applicantName,
            String countryCode,
            CardType cardType) {
        this.applicantName = applicantName;
        this.countryCode = countryCode;
        this.cardType = cardType;
    }

    @PrePersist
    protected void onCreate() {
        creationTimestamp = LocalDateTime.now(MALAYSIA_ZONE);
        updateTimestamp = creationTimestamp;
    }

    @PreUpdate
    protected void onUpdate() {
        updateTimestamp = LocalDateTime.now(MALAYSIA_ZONE);
    }

    public Long getId() {
        return id;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public CardType getCardType() {
        return cardType;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreationTimestamp() {
        return creationTimestamp;
    }

    public LocalDateTime getUpdateTimestamp() {
        return updateTimestamp;
    }
}