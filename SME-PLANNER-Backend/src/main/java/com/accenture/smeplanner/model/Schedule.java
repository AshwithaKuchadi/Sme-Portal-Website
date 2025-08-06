package com.accenture.smeplanner.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter @Setter
@NoArgsConstructor
public class Schedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long smeId;  

    private LocalDate fromDate;
    private LocalDate toDate;

    private LocalTime fromTime;
    private LocalTime toTime;

    @ManyToOne
    @JoinColumn(name = "activity_id")
    private Activity activity;

    private String description;
}

