package com.accenture.smeplanner.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScheduleDTO {
	
	private Long id;

    @NotNull
    private Long smeId;

    @NotNull
    private LocalDate fromDate;

    @NotNull
    private LocalDate toDate;

    @NotNull
    private LocalTime fromTime;

    @NotNull
    private LocalTime toTime;

    @NotNull
    private Long activityId;
    
    private String activityName;

    @NotBlank
    private String description;
}