package com.accenture.smeplanner.service.impl;

import com.accenture.smeplanner.dto.AvailabilityDTO;
import com.accenture.smeplanner.dto.ScheduleDTO;
import com.accenture.smeplanner.model.Schedule;
import com.accenture.smeplanner.model.SME;
import com.accenture.smeplanner.repository.ActivityRepository;
import com.accenture.smeplanner.repository.ScheduleRepository;
import com.accenture.smeplanner.repository.SMERepository;
import com.accenture.smeplanner.service.EffortService;
import com.accenture.smeplanner.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ScheduleServiceImpl implements ScheduleService {

    @Autowired
    private ScheduleRepository scheduleRepo;

    @Autowired
    private ActivityRepository activityRepo;

    @Autowired
    private SMERepository smeRepository;

    @Autowired
    private EffortService effortService;

    @Override
    public Schedule addSchedule(ScheduleDTO dto) {
        validateSchedule(dto);

        Schedule schedule = new Schedule();
        schedule.setSmeId(dto.getSmeId());
        schedule.setFromDate(dto.getFromDate());
        schedule.setToDate(dto.getToDate());
        schedule.setFromTime(dto.getFromTime());
        schedule.setToTime(dto.getToTime());
        schedule.setDescription(dto.getDescription());
        schedule.setActivity(activityRepo.findById(dto.getActivityId()).orElseThrow());

        Schedule savedSchedule = scheduleRepo.save(schedule);

        SME sme = smeRepository.findById(dto.getSmeId())
                .orElseThrow(() -> new RuntimeException("SME not found with id: " + dto.getSmeId()));

        String month = savedSchedule.getFromDate().toString().substring(0, 7);
        String activityType = savedSchedule.getActivity().getName();

        effortService.addEffortForActivity(
                sme,
                month,
                activityType,
                savedSchedule.getFromDate(),
                savedSchedule.getToDate(),
                savedSchedule.getFromTime(),
                savedSchedule.getToTime()
        );

        return savedSchedule;
    }

    @Override
    public void deleteSchedule(Long id) {
        Schedule schedule = scheduleRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Schedule not found"));

        SME sme = smeRepository.findById(schedule.getSmeId())
                .orElseThrow(() -> new RuntimeException("SME not found with id: " + schedule.getSmeId()));

        String month = schedule.getFromDate().toString().substring(0, 7);
        String activityType = schedule.getActivity().getName();

        // 👇 Remove effort before deleting the schedule
        effortService.removeEffortForSchedule(
                sme,
                month,
                activityType,
                schedule.getFromDate(),
                schedule.getToDate(),
                schedule.getFromTime(),
                schedule.getToTime()
        );

        scheduleRepo.deleteById(id);
    }

    @Override
    public Schedule updateSchedule(Long id, ScheduleDTO dto) {
        Schedule schedule = scheduleRepo.findById(id).orElseThrow();
        schedule.setFromDate(dto.getFromDate());
        schedule.setToDate(dto.getToDate());
        schedule.setFromTime(dto.getFromTime());
        schedule.setToTime(dto.getToTime());
        schedule.setActivity(activityRepo.findById(dto.getActivityId()).orElseThrow());
        schedule.setDescription(dto.getDescription());
        return scheduleRepo.save(schedule);
    }

    @Override
    public List<ScheduleDTO> getSchedules(String smeId, YearMonth month) {
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        return scheduleRepo.findSchedulesInMonth(smeId, start, end)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ScheduleDTO convertToDTO(Schedule schedule) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setId(schedule.getId());
        dto.setSmeId(schedule.getSmeId());
        dto.setFromDate(schedule.getFromDate());
        dto.setToDate(schedule.getToDate());
        dto.setFromTime(schedule.getFromTime());
        dto.setToTime(schedule.getToTime());
        dto.setActivityId(schedule.getActivity().getId());
        dto.setActivityName(schedule.getActivity().getName());
        dto.setDescription(schedule.getDescription());
        return dto;
    }

    @Override
    public List<String> getAvailableSMEsByMonth(AvailabilityDTO dto) {
        validateAvailability(dto);

        List<String> allSmeEmails = smeRepository.findAll().stream()
                .map(SME::getEmail)
                .collect(Collectors.toList());

        List<String> busySmeEmails = scheduleRepo.findBusySmeIds(
                dto.getFromDate(),
                dto.getToDate(),
                dto.getFromTime(),
                dto.getToTime()
        );

        return allSmeEmails.stream()
                .filter(email -> !busySmeEmails.contains(email))
                .map(smeRepository::findByEmail)
                .filter(Optional::isPresent)
                .map(opt -> opt.get().getName())
                .collect(Collectors.toList());
    }

    private void validateSchedule(ScheduleDTO dto) {
        LocalDate today = LocalDate.now();
        if (dto.getFromDate().isBefore(today)) {
            throw new IllegalArgumentException("From date must be today or a future date.");
        }
        if (dto.getToDate().isBefore(dto.getFromDate())) {
            throw new IllegalArgumentException("To date must be same or after From date.");
        }
        if (dto.getToTime().equals(dto.getFromTime())) {
            throw new IllegalArgumentException("From time and To time must not be the same.");
        }
        if (dto.getToTime().isBefore(dto.getFromTime())) {
            throw new IllegalArgumentException("To time must be after From time across all days.");
        }
    }

    private void validateAvailability(AvailabilityDTO dto) {
        if (dto.getFromDate() == null || dto.getToDate() == null
                || dto.getFromTime() == null || dto.getToTime() == null) {
            throw new IllegalArgumentException("All date/time fields must be provided");
        }

        if (dto.getToDate().isBefore(dto.getFromDate())) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        if (dto.getFromDate().equals(dto.getToDate())) {
            if (!dto.getToTime().isAfter(dto.getFromTime())) {
                throw new IllegalArgumentException("End time must be after start time");
            }
        }
    }
}
