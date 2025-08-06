package com.accenture.smeplanner.repository;

import com.accenture.smeplanner.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s WHERE s.smeId = :smeId AND s.fromDate <= :end AND s.toDate >= :start")
    List<Schedule> findSchedulesInMonth(
        @Param("smeId") String smeId,
        @Param("start") LocalDate start,
        @Param("end") LocalDate end
    );

    @Query("""
        SELECT DISTINCT s.smeId FROM Schedule s
        WHERE (s.fromDate < :toDate OR (s.fromDate = :toDate AND s.fromTime <= :toTime))
        AND (s.toDate > :fromDate OR (s.toDate = :fromDate AND s.toTime >= :fromTime))
    """)
    List<String> findBusySmeIds(
        @Param("fromDate") LocalDate fromDate,
        @Param("toDate") LocalDate toDate,
        @Param("fromTime") LocalTime fromTime,
        @Param("toTime") LocalTime toTime
    );
}
