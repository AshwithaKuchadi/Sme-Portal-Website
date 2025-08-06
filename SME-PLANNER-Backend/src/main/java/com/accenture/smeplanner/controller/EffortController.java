package com.accenture.smeplanner.controller;

import com.accenture.smeplanner.dto.ActivitySummaryDTO;
import com.accenture.smeplanner.dto.EffortBreakdown;
import com.accenture.smeplanner.model.Effort;
import com.accenture.smeplanner.service.EffortService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/efforts")
@CrossOrigin
public class EffortController {

    @Autowired
    private EffortService service;

    // Supervisor endpoints
    @GetMapping("/{supervisorId}/{month}/all")
    public ResponseEntity<List<Effort>> getAllEffortsByMonth(
            @PathVariable Long supervisorId,
            @PathVariable String month) {
        return ResponseEntity.ok(service.getEffortsBySupervisorAndMonth(supervisorId, month));
    }

    @GetMapping("/{supervisorId}/{month}")
    public ResponseEntity<List<Effort>> getEffortsForSpecificSME(
            @PathVariable Long supervisorId,
            @PathVariable String month,
            @RequestParam(value = "smeName", required = false) String smeName) {
        if (smeName != null && !smeName.isEmpty()) {
            return ResponseEntity.ok(service.getEffortsForSME(supervisorId, month, smeName));
        }
        return ResponseEntity.ok(service.getEffortsBySupervisorAndMonth(supervisorId, month));
    }

    @GetMapping("/{supervisorId}")
    public ResponseEntity<List<Effort>> getAllEffortsBySupervisor(
            @PathVariable Long supervisorId) {
        return ResponseEntity.ok(service.getAllEffortsBySupervisor(supervisorId));
    }

    @GetMapping("/{supervisorId}/{month}/breakdown")
    public ResponseEntity<EffortBreakdown> getEffortBreakdownForSME(
            @PathVariable Long supervisorId,
            @PathVariable String month,
            @RequestParam("smeName") String smeName) {
        return ResponseEntity.ok(service.getEffortBreakdownForSME(supervisorId, month, smeName));
    }

    @GetMapping("/{supervisorId}/{month}/summary")
    public ResponseEntity<List<ActivitySummaryDTO>> getActivitySummary(
            @PathVariable Long supervisorId,
            @PathVariable String month) {
        return ResponseEntity.ok(service.getActivitySummary(supervisorId, month));
    }

    @GetMapping("/{supervisorId}/{month}/reportee-summary")
    public ResponseEntity<List<ActivitySummaryDTO>> getReporteeEffortSummary(
            @PathVariable Long supervisorId,
            @PathVariable String month,
            @RequestParam("smeName") String smeName) {
        return ResponseEntity.ok(service.getReporteeEffortSummary(supervisorId, month, smeName));
    }

    @GetMapping("/{supervisorId}/{month}/structured")
    public ResponseEntity<List<Map<String, Object>>> getStructuredEffortsForSupervisor(
            @PathVariable Long supervisorId,
            @PathVariable String month) {
        return ResponseEntity.ok(service.getStructuredReporteeEfforts(supervisorId, month));
    }

    // ✅✅✅ LEAD Endpoints

    // Get efforts by name (SME or Supervisor) and month
    @GetMapping("/lead/{month}")
    public ResponseEntity<List<Map<String, Object>>> getEffortByNameAndMonth(
            @RequestParam("name") String name,
            @PathVariable String month) {
        return ResponseEntity.ok(service.getEffortByNameAndMonth(name, month));
    }

    // Get all efforts (SME + Supervisor) for a month
    @GetMapping("/lead/{month}/all")
    public ResponseEntity<List<Map<String, Object>>> getAllEffortsForMonth(
            @PathVariable String month) {
        return ResponseEntity.ok(service.getAllEffortsForMonth(month));
    }
}
