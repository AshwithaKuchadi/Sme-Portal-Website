package com.accenture.smeplanner.repository;

import com.accenture.smeplanner.model.SME;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SMERepository extends JpaRepository<SME, Long> {

    // Find SME by email (used for login)
    Optional<SME> findByEmail(String email);
    
    boolean existsByEmail(String email);

    // Fetch all SMEs under a specific supervisor
    @Query("SELECT s FROM SME s WHERE s.supervisor.id = :supervisorId")
    List<SME> findAllBySupervisorId(@Param("supervisorId") Long supervisorId);

    // Search SMEs by name (for auto-suggest)
    @Query("SELECT s FROM SME s WHERE s.supervisor.id = :supervisorId AND LOWER(s.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<SME> searchByName(@Param("supervisorId") Long supervisorId, @Param("query") String query);
 
    List<SME> findByNameContainingIgnoreCase(String name);

    Optional<SME> findByNameIgnoreCase(String name);
    
    List<SME> findAll();
    
    @Query("SELECT s FROM SME s WHERE LOWER(s.supervisor.name) = LOWER(:name)")
    List<SME> findAllBySupervisorName(@Param("name") String name);

    
}
