package com.accenture.smeplanner.controller;

import com.accenture.smeplanner.model.Lead;
import com.accenture.smeplanner.model.SME;
import com.accenture.smeplanner.model.Supervisor;
import com.accenture.smeplanner.service.EffortService;
import com.accenture.smeplanner.service.LeadService;
import com.accenture.smeplanner.service.SMEService;
import com.accenture.smeplanner.service.SupervisorService;
import com.accenture.smeplanner.dto.SmeEffortRowDTO;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/lead")
@CrossOrigin
public class LeadController {

    @Autowired
    private LeadService leadService;

    @Autowired
    private SMEService smeService;

    @Autowired
    private SupervisorService supervisorService;

    @Autowired
    private EffortService effortService;

    @PostMapping("/register")
    public ResponseEntity<Lead> registerLead(@RequestBody Lead lead) {
        return ResponseEntity.ok(leadService.registerLead(lead));
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginLead(@RequestBody Lead lead) {
        Lead validLead = leadService.loginLead(lead.getEmail(), lead.getPassword());
        if (validLead != null) {
            return ResponseEntity.ok(validLead);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    // ✅ Suggest SME names
    @GetMapping("/suggest-smes")
    public ResponseEntity<List<String>> suggestSMEs(@RequestParam String query) {
        return ResponseEntity.ok(smeService.suggestSMENames(query));
    }

    // ✅ Suggest Supervisor names
    @GetMapping("/suggest-supervisors")
    public ResponseEntity<List<String>> suggestSupervisors(@RequestParam String query) {
        return ResponseEntity.ok(supervisorService.suggestSupervisorNames(query));
    }

    

   
    
    @GetMapping("/all-names")
    public ResponseEntity<List<String>> getAllSMEAndSupervisorNames() {
        List<String> smeNames = smeService.getAllSMEs().stream()
            .map(SME::getName)
            .toList();

        List<String> supervisorNames = supervisorService.getAllSupervisors().stream()
            .map(Supervisor::getName)
            .toList();

        // ✅ Use Set to remove duplicates and maintain insertion order
        Set<String> uniqueNames = new LinkedHashSet<>();
        uniqueNames.addAll(smeNames);
        uniqueNames.addAll(supervisorNames);

        return ResponseEntity.ok(new ArrayList<>(uniqueNames));
    }
    
    
    
 // Get SME or Supervisor effort by name and month
    @GetMapping("/effort/{name}/{month}")
    public ResponseEntity<List<Map<String, Object>>> getEffortByNameAndMonth(
            @PathVariable String name,
            @PathVariable String month) {
        return ResponseEntity.ok(effortService.getEffortByNameAndMonth(name, month));
    }

    // Get all SME + supervisor efforts for month
    @GetMapping("/effort/all/{month}")
    public ResponseEntity<List<Map<String, Object>>> getAllEffortsForMonth(@PathVariable String month) {
        return ResponseEntity.ok(effortService.getAllEffortsForMonth(month));
    }



}
