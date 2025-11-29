package com.example.myapplication;

import java.io.Serializable;

public class Trip implements Serializable {
    private String id;
    private String destination;
    private String startDate;
    private String endDate;
    private String tripType; // Radio button selection: Business, Leisure, Adventure
    private boolean isInternational; // Checkbox
    private boolean notificationsEnabled; // Switch
    private String budget;
    private String notes;

    public Trip() {
        this.id = String.valueOf(System.currentTimeMillis());
    }

    public Trip(String id, String destination, String startDate, String endDate, 
                String tripType, boolean isInternational, boolean notificationsEnabled, 
                String budget, String notes) {
        this.id = id;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.tripType = tripType;
        this.isInternational = isInternational;
        this.notificationsEnabled = notificationsEnabled;
        this.budget = budget;
        this.notes = notes;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getTripType() {
        return tripType;
    }

    public void setTripType(String tripType) {
        this.tripType = tripType;
    }

    public boolean isInternational() {
        return isInternational;
    }

    public void setInternational(boolean international) {
        isInternational = international;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }

    public String getBudget() {
        return budget;
    }

    public void setBudget(String budget) {
        this.budget = budget;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

