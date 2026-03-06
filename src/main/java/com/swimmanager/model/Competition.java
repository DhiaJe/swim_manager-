package com.swimmanager.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class Competition {
    private int id;
    private String name;
    private String location;
    private LocalDate date;
    private LocalDate registrationDeadline;
    private String eventTypes; // Comma-separated: "Freestyle,Backstroke,Butterfly"
    private String status; // UPCOMING, ONGOING, COMPLETED, CANCELLED
    private String description;
    private int maxParticipants;
    private List<Integer> registeredSwimmerIds;

    public Competition() {
        this.status = "UPCOMING";
        this.registeredSwimmerIds = new ArrayList<>();
    }

    public Competition(String name, String location, LocalDate date) {
        this();
        this.name = name;
        this.location = location;
        this.date = date;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalDate getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDate registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public String getEventTypes() {
        return eventTypes;
    }

    public void setEventTypes(String eventTypes) {
        this.eventTypes = eventTypes;
    }

    public List<String> getEventTypesList() {
        if (eventTypes == null || eventTypes.isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(eventTypes.split(","));
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public List<Integer> getRegisteredSwimmerIds() {
        return registeredSwimmerIds;
    }

    public void setRegisteredSwimmerIds(List<Integer> registeredSwimmerIds) {
        this.registeredSwimmerIds = registeredSwimmerIds;
    }

    public void addSwimmer(int swimmerId) {
        if (!registeredSwimmerIds.contains(swimmerId)) {
            registeredSwimmerIds.add(swimmerId);
        }
    }

    public void removeSwimmer(int swimmerId) {
        registeredSwimmerIds.remove(Integer.valueOf(swimmerId));
    }

    public int getParticipantCount() {
        return registeredSwimmerIds.size();
    }

    public boolean isRegistrationOpen() {
        if (registrationDeadline == null)
            return true;
        return LocalDate.now().isBefore(registrationDeadline) ||
                LocalDate.now().isEqual(registrationDeadline);
    }

    @Override
    public String toString() {
        return "Competition{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", date=" + date +
                ", status='" + status + '\'' +
                '}';
    }
}
