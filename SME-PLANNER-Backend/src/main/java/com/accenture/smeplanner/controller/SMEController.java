package com.accenture.smeplanner.controller;

import com.accenture.smeplanner.model.SME;
import com.accenture.smeplanner.service.SMEService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sme")
@CrossOrigin
public class SMEController {

    @Autowired
    private SMEService service;

    /**
     * SME Registration
     * Accepts supervisorId in the request payload
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, Object> payload) {
        try {
            SME sme = new SME();
            sme.setName((String) payload.get("name"));
            sme.setEmail((String) payload.get("email"));
            sme.setPassword((String) payload.get("password"));

            Long supervisorId = payload.get("supervisorId") != null
                    ? Long.parseLong(payload.get("supervisorId").toString())
                    : null;

            SME saved = service.register(sme, supervisorId);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    /**
     * SME Login (with optional supervisor linking)
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        try {
            String email = loginData.get("email");
            String password = loginData.get("password");
            Long supervisorId = loginData.get("supervisorId") != null
                    && !loginData.get("supervisorId").isEmpty()
                    ? Long.parseLong(loginData.get("supervisorId"))
                    : null;

            // SME login
            SME sme = service.login(email, password);

            // If supervisorId is provided, link supervisor and save
            if (supervisorId != null) {
                sme = service.linkSupervisor(sme, supervisorId);
            }

            return ResponseEntity.ok(sme);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    /**
     * Get all SMEs under a specific supervisor
     */
    @GetMapping("/reportees/{supervisorId}")
    public ResponseEntity<?> getSMEsBySupervisor(@PathVariable Long supervisorId) {
        try {
            List<SME> smes = service.getSMEsBySupervisor(supervisorId);
            return ResponseEntity.ok(smes);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Auto-suggest SME names for a given supervisor (search query)
     */
    @GetMapping("/search/{supervisorId}")
    public ResponseEntity<List<SME>> searchSMEs(
            @PathVariable Long supervisorId,
            @RequestParam("query") String query) {
        List<SME> smes = service.searchSMEByName(supervisorId, query);
        return ResponseEntity.ok(smes);
    }
}
