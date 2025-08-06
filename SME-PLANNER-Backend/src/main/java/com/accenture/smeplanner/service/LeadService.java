package com.accenture.smeplanner.service;

import com.accenture.smeplanner.model.Lead;

public interface LeadService {
    Lead registerLead(Lead lead);
    Lead loginLead(String email, String password);
}
