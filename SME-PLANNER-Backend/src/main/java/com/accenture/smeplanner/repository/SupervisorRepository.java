package com.accenture.smeplanner.repository;

import com.accenture.smeplanner.model.Supervisor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SupervisorRepository extends JpaRepository<Supervisor, Long> {
    
    // Find supervisor by email
    Optional<Supervisor> findByEmail(String email);

    // (Optional) Find supervisor by name
    Optional<Supervisor> findByNameIgnoreCase(String name);
    
    List<Supervisor> findByNameContainingIgnoreCase(String name);

    // (Optional) Fetch all supervisor names (lightweight query)
    @Query("SELECT s FROM Supervisor s")
    List<Supervisor> findAllSupervisors();
}
