package com.compscienceclub.data;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Event extends AbstractEntity {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must be less than 200 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Column(length = 1000)
    private String description;

    @NotNull(message = "Event date is required")
    private LocalDate eventDate;

    @NotNull(message = "Event time is required")
    private LocalTime eventTime;

    @NotBlank(message = "Location is required")
    private String location;

    private String category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizer_id")
    private User organizer;

    private String imageUrl;

    @Min(value = 1, message = "Maximum attendees must be at least 1")
    @Max(value = 1000, message = "Maximum attendees cannot exceed 1000")
    private Integer maxAttendees;

    @Enumerated(EnumType.STRING)
    private EventStatus status = EventStatus.PENDING;

    @Column(name = "registration_deadline")
    private LocalDate registrationDeadline;

    @ManyToMany(mappedBy = "registeredEvents", fetch = FetchType.LAZY)
    private List<User> registeredUsers = new ArrayList<>();

    public Event() {}

    // Getters and setters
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

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public LocalTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalTime eventTime) {
        this.eventTime = eventTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public User getOrganizer() {
        return organizer;
    }

    public void setOrganizer(User organizer) {
        this.organizer = organizer;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getMaxAttendees() {
        return maxAttendees;
    }

    public void setMaxAttendees(Integer maxAttendees) {
        this.maxAttendees = maxAttendees;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public LocalDate getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDate registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public List<User> getRegisteredUsers() {
        return registeredUsers;
    }

    public void setRegisteredUsers(List<User> registeredUsers) {
        this.registeredUsers = registeredUsers;
    }

    // Helper methods
    public boolean isUpcoming() {
        return LocalDate.now().isBefore(eventDate);
    }

    public boolean isRegistrationOpen() {
        if (registrationDeadline == null) {
            return LocalDate.now().isBefore(eventDate.minusDays(1));
        }
        return LocalDate.now().isBefore(registrationDeadline);
    }

    public int getCurrentAttendees() {
        return registeredUsers.size();
    }

    public boolean hasAvailableSpots() {
        if (maxAttendees == null) return true;
        return getCurrentAttendees() < maxAttendees;
    }

    public String getEventDateTimeString() {
        return eventDate + " at " + eventTime;
    }

    public enum EventStatus {
        PENDING("Pending Approval"),
        APPROVED("Approved"),
        CANCELLED("Cancelled"),
        COMPLETED("Completed");

        private final String displayName;

        EventStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }
}
