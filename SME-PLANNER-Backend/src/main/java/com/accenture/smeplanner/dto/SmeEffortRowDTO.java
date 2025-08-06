package com.accenture.smeplanner.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SmeEffortRowDTO {
    private String smeName;
    private double calendarTrainingHours;
    private int calendarTrainingCount;

    private double blendedTrainingHours;
    private int blendedTrainingCount;

    private double adhocTrainingHours;
    private int adhocTrainingCount;

    private double contentDevelopmentHours;
    private int contentDevelopmentCount;

    private double timeOffHours;
    private int timeOffCount;
}
