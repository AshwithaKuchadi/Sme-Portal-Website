package com.accenture.smeplanner.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.accenture.smeplanner.model.Lead;
import com.accenture.smeplanner.repository.LeadRepository;
import com.accenture.smeplanner.service.LeadService;

@Service
public class LeadServiceImpl implements LeadService {

    @Autowired
    private LeadRepository leadRepository;

    @Override
    public Lead registerLead(Lead lead) {
        return leadRepository.save(lead);
    }

    @Override
    public Lead loginLead(String email, String password) {
        Lead lead = leadRepository.findByEmail(email);
        if (lead != null && lead.getPassword().equals(password)) {
            return lead;
        }
        return null;
    }
}

