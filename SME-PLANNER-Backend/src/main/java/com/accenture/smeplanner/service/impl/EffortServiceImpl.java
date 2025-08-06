package com.accenture.smeplanner.service.impl;

import com.accenture.smeplanner.dto.ActivitySummaryDTO;
import com.accenture.smeplanner.dto.EffortBreakdown;
import com.accenture.smeplanner.model.Effort;
import com.accenture.smeplanner.model.SME;
import com.accenture.smeplanner.model.Supervisor;
import com.accenture.smeplanner.repository.EffortRepository;
import com.accenture.smeplanner.repository.SMERepository;
import com.accenture.smeplanner.repository.SupervisorRepository;
import com.accenture.smeplanner.service.EffortService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EffortServiceImpl implements EffortService {

    @Autowired
    private EffortRepository effortRepository;

    @Autowired
    private SMERepository smeRepository;

    @Autowired
    private SupervisorRepository supervisorRepository;

    private String resolveCategory(String activityType) {
        switch (activityType.toLowerCase()) {
            case "lateral calendar training full day":
            case "lateral calendar training half day":
            case "calendar training":
            case "full day":
            case "half day":
                return "Calendar Training";
            case "blended training":
                return "Blended Training";
            case "adhoc training":
                return "Adhoc Training";
            case "content development":
                return "Content Development";
            case "evaluation":
                return "Evaluation";
            case "skill upgrade":
                return "Skill Upgrade";
            case "program and session planning":
                return "Management";
            case "leave":
            case "public holiday":
                return "Time Off";
            default:
                return "Other";
        }
    }

    private long getWorkingDays(LocalDate start, LocalDate end) {
        return start.datesUntil(end.plusDays(1))
                .filter(d -> d.getDayOfWeek().getValue() < 6)
                .count();
    }

    @Override
    public void addEffortForActivity(SME sme, String month, String activityType,
                                     LocalDate startDate, LocalDate endDate,
                                     LocalTime fromTime, LocalTime toTime) {

        String category = resolveCategory(activityType);
        double hoursPerDay = Duration.between(fromTime, toTime).toMinutes() / 60.0;

        long workingDays = getWorkingDays(startDate, endDate);
        boolean countable = !(activityType.equalsIgnoreCase("leave") || activityType.equalsIgnoreCase("public holiday"));

        Effort effort = effortRepository.findBySmeAndMonthAndCategory(sme, month, category);
        if (effort == null) {
            effort = new Effort(sme, month, 0.0, category);
        }

        if (countable) {
            effort.setActivityCount(effort.getActivityCount() + (int) workingDays);
        }

        effort.setHours(effort.getHours() + (hoursPerDay * workingDays));
        effortRepository.save(effort);
    }

    @Override
    public void removeEffortForSchedule(SME sme, String month, String activityType,
                                        LocalDate startDate, LocalDate endDate,
                                        LocalTime fromTime, LocalTime toTime) {

        String category = resolveCategory(activityType);
        double hoursPerDay = Duration.between(fromTime, toTime).toMinutes() / 60.0;
        long workingDays = getWorkingDays(startDate, endDate);
        boolean countable = !(activityType.equalsIgnoreCase("leave") || activityType.equalsIgnoreCase("public holiday"));

        Effort effort = effortRepository.findBySmeAndMonthAndCategory(sme, month, category);

        if (effort != null) {
            int newCount = effort.getActivityCount();
            if (countable) {
                newCount -= (int) workingDays;
            }

            double newHours = effort.getHours() - (hoursPerDay * workingDays);

            if (newCount <= 0 && newHours <= 0) {
                effortRepository.delete(effort);
            } else {
                effort.setActivityCount(Math.max(newCount, 0));
                effort.setHours(Math.max(newHours, 0));
                effortRepository.save(effort);
            }
        }
    }

    @Override
    public List<Effort> getEffortsBySupervisorAndMonth(Long supervisorId, String month) {
        return effortRepository.findEffortsBySupervisorAndMonthRange(supervisorId, month, month);
    }

    @Override
    public List<Effort> getEffortsForSME(Long supervisorId, String month, String smeName) {
        return effortRepository.findEffortsBySupervisorAndMonthRange(supervisorId, month, month)
                .stream()
                .filter(e -> e.getSme().getName().equalsIgnoreCase(smeName))
                .collect(Collectors.toList());
    }

    @Override
    public List<Effort> getAllEffortsBySupervisor(Long supervisorId) {
        return effortRepository.findEffortsBySupervisorAndMonthRange(supervisorId, "0000-00", "9999-99");
    }

    @Override
    public EffortBreakdown getEffortBreakdownForSME(Long supervisorId, String month, String smeName) {
        List<Effort> efforts = getEffortsForSME(supervisorId, month, smeName);

        Map<String, Double> hoursByCategory = efforts.stream()
                .collect(Collectors.groupingBy(Effort::getCategory,
                        Collectors.summingDouble(Effort::getHours)));

        Map<String, Integer> countByCategory = efforts.stream()
                .collect(Collectors.groupingBy(Effort::getCategory,
                        Collectors.summingInt(Effort::getActivityCount)));

        return new EffortBreakdown(smeName, month, hoursByCategory, countByCategory);
    }

    @Override
    public List<ActivitySummaryDTO> getActivitySummary(Long supervisorId, String month) {
        List<Effort> efforts = getEffortsBySupervisorAndMonth(supervisorId, month);
        return efforts.stream()
                .collect(Collectors.groupingBy(Effort::getCategory))
                .entrySet()
                .stream()
                .map(entry -> new ActivitySummaryDTO(
                        entry.getKey(),
                        entry.getValue().stream().mapToInt(Effort::getActivityCount).sum(),
                        entry.getValue().stream().mapToDouble(Effort::getHours).sum()
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<ActivitySummaryDTO> getReporteeEffortSummary(Long supervisorId, String month, String smeName) {
        List<Effort> efforts = getEffortsForSME(supervisorId, month, smeName);
        return efforts.stream()
                .map(e -> new ActivitySummaryDTO(e.getCategory(), e.getActivityCount(), e.getHours()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getStructuredReporteeEfforts(Long supervisorId, String month) {
        List<Effort> efforts = getEffortsBySupervisorAndMonth(supervisorId, month);

        Map<Long, List<Effort>> effortsBySme = efforts.stream()
                .collect(Collectors.groupingBy(e -> e.getSme().getId()));

        List<SME> smes = smeRepository.findAllBySupervisorId(supervisorId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (SME sme : smes) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("SME Name", sme.getName());

            List<Effort> smeEfforts = effortsBySme.getOrDefault(sme.getId(), new ArrayList<>());

            for (Effort effort : smeEfforts) {
                String category = effort.getCategory();
                String hoursKey = category + " Hours";
                String countKey = category + " Count";

                double hours = (double) row.getOrDefault(hoursKey, 0.0);
                int count = (int) row.getOrDefault(countKey, 0);

                row.put(hoursKey, hours + effort.getHours());
                row.put(countKey, count + effort.getActivityCount());
            }

            result.add(row);
        }

        return result;
    }


    @Override
    public List<Map<String, Object>> getAllEffortsForMonth(String month) {
        List<Map<String, Object>> allEfforts = new ArrayList<>();

        List<Supervisor> allSupervisors = supervisorRepository.findAll();

        for (Supervisor supervisor : allSupervisors) {
            // 1. Add SME efforts under this supervisor
            allEfforts.addAll(getStructuredReporteeEfforts(supervisor.getId(), month));

            // 2. Add this supervisor's own effort row (even if empty)
            List<Effort> supervisorEfforts = effortRepository.findEffortsBySupervisorIdAndMonth(supervisor.getId(), month);
            String supervisorName = supervisor.getName() + " (Supervisor)";
            Map<String, Object> row = createEffortRow(supervisorName, supervisorEfforts);
            allEfforts.add(row);
        }

        return allEfforts;
    }

    @Override
    public List<Map<String, Object>> getEffortByNameAndMonth(String name, String month) {
        String trimmedName = name.trim();

        // Check if it's an SME
        Optional<SME> smeOpt = smeRepository.findByNameIgnoreCase(trimmedName);
        if (smeOpt.isPresent()) {
            SME sme = smeOpt.get();

            // If SME is actually a supervisor (no supervisor_id), handle separately
            if (sme.getSupervisor() == null) {
                Optional<Supervisor> supOpt = supervisorRepository.findByNameIgnoreCase(trimmedName);
                if (supOpt.isPresent()) {
                    List<Effort> supervisorEfforts = effortRepository.findEffortsBySupervisorIdAndMonth(supOpt.get().getId(), month);
                    if (!supervisorEfforts.isEmpty()) {
                        return List.of(createEffortRow(trimmedName + " (Supervisor)", supervisorEfforts));
                    }
                }
            } else {
                // Normal SME - get structured effort
                return getStructuredReporteeEfforts(sme.getSupervisor().getId(), month).stream()
                        .filter(row -> trimmedName.equalsIgnoreCase((String) row.get("SME Name")))
                        .collect(Collectors.toList());
            }
        }

        // Check if it's a supervisor directly
        Optional<Supervisor> supervisorOpt = supervisorRepository.findByNameIgnoreCase(trimmedName);
        if (supervisorOpt.isPresent()) {
            List<Effort> supervisorEfforts = effortRepository.findEffortsBySupervisorIdAndMonth(supervisorOpt.get().getId(), month);
            if (!supervisorEfforts.isEmpty()) {
                return List.of(createEffortRow(trimmedName + " (Supervisor)", supervisorEfforts));
            }
        }

        // If SME name is not found directly, try if name matches supervisor name with reportees
        List<SME> smes = smeRepository.findAllBySupervisorName(trimmedName);
        if (!smes.isEmpty()) {
            List<Map<String, Object>> allEfforts = new ArrayList<>();
            for (SME sme : smes) {
                if (sme.getSupervisor() != null) {
                    allEfforts.addAll(getStructuredReporteeEfforts(sme.getSupervisor().getId(), month).stream()
                            .filter(row -> sme.getName().equalsIgnoreCase((String) row.get("SME Name")))
                            .collect(Collectors.toList()));
                }
            }
            return allEfforts;
        }

        // No match found
        return new ArrayList<>();
    }
    
    private Map<String, Object> createEffortRow(String name, List<Effort> efforts) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("SME Name", name);

        Set<String> categories = Set.of("Training", "Project", "Adhoc", "Time Off", "Leave", "Public Holiday");

        for (String cat : categories) {
            row.put(cat + " Hours", 0.0);
            row.put(cat + " Count", 0);
        }

        for (Effort effort : efforts) {
            String category = effort.getCategory();
            String hoursKey = category + " Hours";
            String countKey = category + " Count";

            double hours = (double) row.getOrDefault(hoursKey, 0.0);
            int count = (int) row.getOrDefault(countKey, 0);

            row.put(hoursKey, hours + effort.getHours());
            row.put(countKey, count + effort.getActivityCount());
        }

        return row;
    }

    

    
        }