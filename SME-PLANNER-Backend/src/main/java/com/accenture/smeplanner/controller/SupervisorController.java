package com.accenture.smeplanner.controller;

import com.accenture.smeplanner.model.Supervisor;
import com.accenture.smeplanner.service.SupervisorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/supervisor")
@CrossOrigin
public class SupervisorController {

    @Autowired
    private SupervisorService service;

    // Register Supervisor
    @PostMapping("/register")
    public ResponseEntity<Supervisor> register(@RequestBody Supervisor supervisor) {
        Supervisor saved = service.register(supervisor);
        return ResponseEntity.ok(saved);
    }

    // Supervisor Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email") != null ? loginData.get("email").trim() : "";
        String password = loginData.get("password") != null ? loginData.get("password").trim() : "";

        if (email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email and password are required");
        }

        try {
            Supervisor sup = service.login(email, password);
            return ResponseEntity.ok(sup);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                 .body("Login failed: " + e.getMessage());
        }
    }

    // Fetch all Supervisors (for SME to choose during login)
    @GetMapping("/all")
    public ResponseEntity<?> getAllSupervisors() {
        try {
            List<Supervisor> supervisors = service.getAllSupervisors();
            return ResponseEntity.ok(supervisors);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Failed to fetch supervisors: " + e.getMessage());
        }
    }
}
