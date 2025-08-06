package com.accenture.smeplanner.controller;

import java.time.YearMonth;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.accenture.smeplanner.dto.AvailabilityDTO;
import com.accenture.smeplanner.dto.ScheduleDTO;
import com.accenture.smeplanner.model.Schedule;
import com.accenture.smeplanner.service.ScheduleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {

    @Autowired 
    private ScheduleService scheduleService;

    @PostMapping
    public ResponseEntity<?> addSchedule(@RequestBody @Valid ScheduleDTO dto) {
        Schedule s = scheduleService.addSchedule(dto);
        String msg = dto.getFromDate().equals(dto.getToDate()) ?
                String.format("Submission Received. SME submitted data for %s from %s to %s",
                        dto.getFromDate(), dto.getFromTime(), dto.getToTime()) :
                String.format("Submission Receive. SME submitted data for %s to %s and timing from %s to %s",
                        dto.getFromDate(), dto.getToDate(), dto.getFromTime(), dto.getToTime());
        return ResponseEntity.ok(msg);
    }

    @GetMapping("/{smeId}/{month}")
    public List<ScheduleDTO> getSchedules(@PathVariable String smeId, @PathVariable String month) {
        return scheduleService.getSchedules(smeId, YearMonth.parse(month));
    }

    @PutMapping("/{id}")
    public Schedule updateSchedule(@PathVariable Long id, @RequestBody @Valid ScheduleDTO dto) {
        return scheduleService.updateSchedule(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteSchedule(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
    }

    
    @PostMapping("/availability/month")
    public ResponseEntity<List<String>> checkMonthlyAvailability(@Valid @RequestBody AvailabilityDTO dto) {
        return ResponseEntity.ok(scheduleService.getAvailableSMEsByMonth(dto));
    }
}
