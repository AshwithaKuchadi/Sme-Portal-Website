package com.accenture.smeplanner.service;

import com.accenture.smeplanner.model.Supervisor;
import com.accenture.smeplanner.repository.SupervisorRepository;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
public class SupervisorService {

    private static final Logger log = LoggerFactory.getLogger(SupervisorService.class);

    @Autowired
    private SupervisorRepository repository;

    /**
     * Register a new Supervisor
     */
    public Supervisor register(Supervisor supervisor) {
        if (repository.findByEmail(supervisor.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists!");
        }
        return repository.save(supervisor);
    }

    /**
     * Supervisor login method
     * - Trims email and password to avoid spaces
     * - Logs login attempts
     * - Throws exception if credentials are invalid
     */
    public Supervisor login(String email, String password) {
        String trimmedEmail = email.trim();
        String trimmedPassword = password.trim();

        log.info("Supervisor login attempt with email: {}", trimmedEmail);

        return repository.findByEmail(trimmedEmail)
                .filter(sup -> sup.getPassword().trim().equals(trimmedPassword))
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
    }

    /**
     * Fetch all supervisors
     */
    public List<Supervisor> getAllSupervisors() {
        return repository.findAll();
    }

    /**
     * Fetch supervisor by ID
     */
    public Supervisor getSupervisorById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supervisor not found with ID: " + id));
    }
    
    public List<String> getAllSupervisorNames() {
        return repository.findAll().stream()
                .map(Supervisor::getName)
                .toList();
    }
    
    public List<String> suggestSupervisorNames(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        return repository.findAll().stream()
                .map(Supervisor::getName)
                .filter(name -> name.toLowerCase().contains(query.toLowerCase()))
                .toList();
    }


    
    

}
