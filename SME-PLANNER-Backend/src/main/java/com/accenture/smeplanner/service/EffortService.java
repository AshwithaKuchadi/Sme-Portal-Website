package com.accenture.smeplanner.service;

import com.accenture.smeplanner.dto.ActivitySummaryDTO;
import com.accenture.smeplanner.dto.EffortBreakdown;
import com.accenture.smeplanner.dto.SmeEffortRowDTO;
import com.accenture.smeplanner.model.Effort;
import com.accenture.smeplanner.model.SME;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public interface EffortService {

    void addEffortForActivity(SME sme, String month, String activityType,
                              LocalDate startDate, LocalDate endDate,
                              LocalTime fromTime, LocalTime toTime);

    void removeEffortForSchedule(SME sme, String month, String activityType,
                                 LocalDate fromDate, LocalDate toDate,
                                 LocalTime fromTime, LocalTime toTime);

    List<Effort> getEffortsBySupervisorAndMonth(Long supervisorId, String month);

    List<Effort> getEffortsForSME(Long supervisorId, String month, String smeName);

    List<Effort> getAllEffortsBySupervisor(Long supervisorId);

    EffortBreakdown getEffortBreakdownForSME(Long supervisorId, String month, String smeName);

    List<ActivitySummaryDTO> getActivitySummary(Long supervisorId, String month);

    List<ActivitySummaryDTO> getReporteeEffortSummary(Long supervisorId, String month, String smeName);

    // ✅ New Method for Tabular SME Report
    List<Map<String, Object>> getStructuredReporteeEfforts(Long supervisorId, String month);
    
    List<Map<String, Object>> getEffortByNameAndMonth(String name, String month);
    List<Map<String, Object>> getAllEffortsForMonth(String month);

  
    
    
    


}
