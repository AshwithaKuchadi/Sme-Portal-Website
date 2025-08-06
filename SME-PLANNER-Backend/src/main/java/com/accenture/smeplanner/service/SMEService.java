package com.accenture.smeplanner.service;

import com.accenture.smeplanner.model.SME;
import com.accenture.smeplanner.model.Supervisor;
import com.accenture.smeplanner.repository.SMERepository;
import com.accenture.smeplanner.repository.SupervisorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SMEService {

    @Autowired
    private SMERepository repo;

    @Autowired
    private SupervisorRepository supervisorRepo;

    /* ------------------------------------------------------------------
     * Register a new SME with Supervisor ID
     * ------------------------------------------------------------------ */
    @Transactional
    public SME register(SME sme, Long supervisorId) {
        if (sme == null) {
            throw new RuntimeException("SME payload cannot be null");
        }
        if (sme.getEmail() == null || sme.getEmail().trim().isEmpty()) {
            throw new RuntimeException("Email is required");
        }
        if (repo.findByEmail(sme.getEmail().trim()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        sme.setEmail(sme.getEmail().trim());

        // Link Supervisor if ID is provided
        if (supervisorId != null) {
            Supervisor supervisor = supervisorRepo.findById(supervisorId)
                    .orElseThrow(() -> new RuntimeException("Supervisor not found with id: " + supervisorId));
            sme.setSupervisor(supervisor);
        }

        return repo.save(sme);
    }

    /* ------------------------------------------------------------------
     * SME login
     * ------------------------------------------------------------------ */
    @Transactional(readOnly = true)
    public SME login(String email, String password) {
        if (email == null || password == null) {
            throw new RuntimeException("Email and password are required");
        }
        SME sme = repo.findByEmail(email.trim())
                .orElseThrow(() -> new RuntimeException("Email not registered"));
        if (!sme.getPassword().equals(password)) {
            throw new RuntimeException("Wrong password");
        }
        return sme;
    }

    /* ------------------------------------------------------------------
     * Link an SME to a Supervisor (if needed separately)
     * ------------------------------------------------------------------ */
    @Transactional
    public SME linkSupervisor(SME sme, Long supervisorId) {
        if (sme == null) {
            throw new RuntimeException("SME cannot be null");
        }
        if (supervisorId != null) {
            Supervisor supervisor = supervisorRepo.findById(supervisorId)
                    .orElseThrow(() -> new RuntimeException("Supervisor not found"));
            sme.setSupervisor(supervisor);
            return repo.save(sme);
        }
        return sme;
    }

    /* ------------------------------------------------------------------
     * Update SME details
     * ------------------------------------------------------------------ */
    @Transactional
    public SME updateSME(SME sme) {
        if (sme.getId() == null || !repo.existsById(sme.getId())) {
            throw new RuntimeException("SME not found for update");
        }
        return repo.save(sme);
    }

    /* ------------------------------------------------------------------
     * Get all SMEs under a specific supervisor
     * ------------------------------------------------------------------ */
    @Transactional(readOnly = true)
    public List<SME> getSMEsBySupervisor(Long supervisorId) {
        if (supervisorId == null) {
            throw new RuntimeException("Supervisor ID is required");
        }
        if (!supervisorRepo.existsById(supervisorId)) {
            throw new RuntimeException("Supervisor not found");
        }
        return repo.findAllBySupervisorId(supervisorId);
    }

    /* ------------------------------------------------------------------
     * Auto-suggest SMEs by name (for a supervisor)
     * ------------------------------------------------------------------ */
    @Transactional(readOnly = true)
    public List<SME> searchSMEByName(Long supervisorId, String query) {
        if (supervisorId == null) {
            throw new RuntimeException("Supervisor ID is required");
        }
        if (query == null || query.trim().isEmpty()) {
            return List.of();  // return empty list if query is empty
        }
        return repo.searchByName(supervisorId, query.trim());
    }
    
    @Transactional(readOnly = true)
    public List<String> getAllSMENames() {
        return repo.findAll().stream()
                .map(SME::getName)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<SME> getAllSMEs() {
        return repo.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<String> suggestSMENames(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        return repo.findAll().stream()
                .map(SME::getName)
                .filter(name -> name.toLowerCase().contains(query.trim().toLowerCase()))
                .toList();
    }



}
