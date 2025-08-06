package com.accenture.smeplanner.service;

import com.accenture.smeplanner.dto.AvailabilityDTO;
import com.accenture.smeplanner.dto.ScheduleDTO;
import com.accenture.smeplanner.model.Schedule;

import java.time.YearMonth;
import java.util.List;

public interface ScheduleService {

    Schedule addSchedule(ScheduleDTO dto);

    List<ScheduleDTO> getSchedules(String smeId, YearMonth month);

    void deleteSchedule(Long id);

    Schedule updateSchedule(Long id, ScheduleDTO dto);

   
    List<String> getAvailableSMEsByMonth(AvailabilityDTO dto);
}
