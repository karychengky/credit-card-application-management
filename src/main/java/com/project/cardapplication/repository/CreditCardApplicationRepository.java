package com.project.cardapplication.repository;

import com.project.cardapplication.entity.CreditCardApplication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditCardApplicationRepository extends JpaRepository<CreditCardApplication, Long> {
}