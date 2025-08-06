package com.accenture.smeplanner.repository;

import com.accenture.smeplanner.model.Effort;
import com.accenture.smeplanner.model.SME;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EffortRepository extends JpaRepository<Effort, Long> {

    Effort findBySmeAndMonthAndCategory(SME sme, String month, String category);

    @Query("SELECT e FROM Effort e WHERE e.sme.supervisor.id = :supervisorId AND e.month BETWEEN :startMonth AND :endMonth")
    List<Effort> findEffortsBySupervisorAndMonthRange(
            @Param("supervisorId") Long supervisorId,
            @Param("startMonth") String startMonth,
            @Param("endMonth") String endMonth);

    @Query("SELECT e FROM Effort e WHERE LOWER(e.sme.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Effort> findEffortsBySMEName(@Param("name") String name);

    @Query("SELECT e FROM Effort e WHERE LOWER(e.sme.supervisor.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Effort> findEffortsBySupervisorName(@Param("name") String name);

    // ✅ NEW: Search by SME or Supervisor name and filter by month
    @Query("SELECT e FROM Effort e WHERE " +
           "(LOWER(e.sme.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(e.sme.supervisor.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND e.month = :month")
    List<Effort> findEffortsBySMEOrSupervisorNameAndMonth(@Param("name") String name, @Param("month") String month);

    // ✅ NEW: Fetch all SME and Supervisor efforts for a month
    @Query("SELECT e FROM Effort e WHERE e.month = :month")
    List<Effort> findAllEffortsByMonth(@Param("month") String month);
    
    @Query("SELECT e FROM Effort e WHERE e.sme.supervisor.id = :supervisorId AND e.month = :month")
    List<Effort> findEffortsBySupervisorIdAndMonth(@Param("supervisorId") Long supervisorId, @Param("month") String month);

}
