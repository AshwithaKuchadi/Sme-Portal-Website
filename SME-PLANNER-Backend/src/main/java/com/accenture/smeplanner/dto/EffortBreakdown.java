package com.accenture.smeplanner.dto;

import java.util.Map;

public class EffortBreakdown {

    private String smeName;
    private String month;
    private Map<String, Double> hoursByCategory;
    private Map<String, Integer> countByCategory;

    public EffortBreakdown(String smeName, String month,
                           Map<String, Double> hoursByCategory,
                           Map<String, Integer> countByCategory) {
        this.smeName = smeName;
        this.month = month;
        this.hoursByCategory = hoursByCategory;
        this.countByCategory = countByCategory;
    }

    public String getSmeName() {
        return smeName;
    }

    public void setSmeName(String smeName) {
        this.smeName = smeName;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Map<String, Double> getHoursByCategory() {
        return hoursByCategory;
    }

    public void setHoursByCategory(Map<String, Double> hoursByCategory) {
        this.hoursByCategory = hoursByCategory;
    }

    public Map<String, Integer> getCountByCategory() {
        return countByCategory;
    }

    public void setCountByCategory(Map<String, Integer> countByCategory) {
        this.countByCategory = countByCategory;
    }
}
