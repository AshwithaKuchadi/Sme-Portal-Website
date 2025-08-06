package com.accenture.smeplanner.repository;

import com.accenture.smeplanner.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    /**
     * Get count of activities grouped by category.
     */
    @Query("SELECT a.category, COUNT(a) FROM Activity a GROUP BY a.category")
    List<Object[]> getActivityCountByCategory();
}
