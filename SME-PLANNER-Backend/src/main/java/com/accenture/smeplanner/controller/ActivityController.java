// ActivityController.java
package com.accenture.smeplanner.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.accenture.smeplanner.model.Activity;
import com.accenture.smeplanner.repository.ActivityRepository;

@RestController
@RequestMapping("/api/activities")
@CrossOrigin // Allows frontend to call APIs
public class ActivityController {

    @Autowired
    private ActivityRepository activityRepository;

    // 1. Get all activities
    @GetMapping
    public List<Activity> getAllActivities() {
        return activityRepository.findAll();
    }

    // 2. Insert a new activity (only name & category)
    @PostMapping
    public Activity createActivity(@RequestBody Activity activity) {
        return activityRepository.save(activity);
    }

    // 3. Get count of activities grouped by category
    @GetMapping("/summary")
    public List<Object[]> getActivityCountByCategory() {
        return activityRepository.getActivityCountByCategory();
    }
}
