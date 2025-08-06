package com.accenture.smeplanner.model;

import jakarta.persistence.*;

@Entity
@Table(name = "efforts")
public class Effort {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sme_id", nullable = false)
    private SME sme;  // Reference to SME entity

    @Column(nullable = false)
    private String month; // Format: YYYY-MM

    @Column(nullable = false)
    private double hours;  // Hours spent on this activity (supports fractional like 4.5)

    @Column(name = "category", nullable = false)
    private String category;  // Activity category (e.g., Calendar Training, Blended, etc.)

    @Column(name = "activity_count", nullable = false)
    private int activityCount;  // Number of activities performed in this category

    // --- Constructors ---
    public Effort() {}

    public Effort(SME sme, String month, double hours, String category) {
        this.sme = sme;
        this.month = month;
        this.hours = hours;
        this.category = category;
        this.activityCount = 0;
    }

    // --- Getters and Setters ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SME getSme() {
        return sme;
    }

    public void setSme(SME sme) {
        this.sme = sme;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public double getHours() {
        return hours;
    }

    public void setHours(double hours) {
        this.hours = hours;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getActivityCount() {
        return activityCount;
    }

    public void setActivityCount(int activityCount) {
        this.activityCount = activityCount;
    }
}
