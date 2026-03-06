package com.swimmanager.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


public class TrainingSession {
    private int id;
    private int trainerId;
    private String title;
    private String description;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String location; // Pool name or lane
    private String sessionType; // GENERAL, TECHNIQUE, ENDURANCE, SPEED, COMPETITION_PREP
    private int maxCapacity;
    private List<Integer> swimmerIds;
    private boolean active;

    public TrainingSession() {
        this.swimmerIds = new ArrayList<>();
        this.active = true;
    }

    public TrainingSession(int trainerId, String title, DayOfWeek dayOfWeek,
            LocalTime startTime, LocalTime endTime) {
        this();
        this.trainerId = trainerId;
        this.title = title;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTrainerId() {
        return trainerId;
    }

    public void setTrainerId(int trainerId) {
        this.trainerId = trainerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(DayOfWeek dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getSessionType() {
        return sessionType;
    }

    public void setSessionType(String sessionType) {
        this.sessionType = sessionType;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public List<Integer> getSwimmerIds() {
        return swimmerIds;
    }

    public void setSwimmerIds(List<Integer> swimmerIds) {
        this.swimmerIds = swimmerIds;
    }

    public void addSwimmer(int swimmerId) {
        if (!swimmerIds.contains(swimmerId)) {
            swimmerIds.add(swimmerId);
        }
    }

    public void removeSwimmer(int swimmerId) {
        swimmerIds.remove(Integer.valueOf(swimmerId));
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getCurrentEnrollment() {
        return swimmerIds.size();
    }

    public boolean hasCapacity() {
        return maxCapacity == 0 || swimmerIds.size() < maxCapacity;
    }

    public String getTimeRange() {
        return startTime + " - " + endTime;
    }

    @Override
    public String toString() {
        return "TrainingSession{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", dayOfWeek=" + dayOfWeek +
                ", time='" + getTimeRange() + '\'' +
                '}';
    }
}
