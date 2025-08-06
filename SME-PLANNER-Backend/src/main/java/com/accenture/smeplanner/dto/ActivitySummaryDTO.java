package com.accenture.smeplanner.dto;

public class ActivitySummaryDTO {
    private String category;
    private long activityCount;
    private double totalHours;

    public ActivitySummaryDTO(String category, long activityCount, double totalHours) {
        this.category = category;
        this.activityCount = activityCount;
        this.totalHours = totalHours;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getActivityCount() {
        return activityCount;
    }

    public void setActivityCount(long activityCount) {
        this.activityCount = activityCount;
    }

    public double getTotalHours() {
        return totalHours;
    }

    public void setTotalHours(double totalHours) {
        this.totalHours = totalHours;
    }
}
