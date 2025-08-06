package com.accenture.smeplanner.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.accenture.smeplanner.model.Lead;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    Lead findByEmail(String email);
}

