package com.compscienceclub.services;

import com.compscienceclub.data.Event;
import com.compscienceclub.data.EventRepository;
import com.compscienceclub.data.User;
import com.compscienceclub.data.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Event> getUpcomingEvents() {
        return eventRepository.findUpcomingEvents(LocalDate.now());
    }

    public List<Event> getEventsByCategory(String category) {
        return eventRepository.findByCategoryAndStatus(category, Event.EventStatus.APPROVED);
    }

    public List<Event> getEventsByDateRange(LocalDate startDate, LocalDate endDate) {
        return eventRepository.findByDateRangeAndStatus(startDate, endDate, Event.EventStatus.APPROVED);
    }

    @Transactional
    public Event createEvent(Event event) {
        // Get current authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && !auth.getName().equals("anonymousUser")) {
            Optional<User> currentUser = userRepository.findByEmail(auth.getName());
            if (currentUser.isPresent()) {
                event.setOrganizer(currentUser.get());
            }
        }
        
        event.setStatus(Event.EventStatus.PENDING);
        return eventRepository.save(event);
    }

    @Transactional
    public Event approveEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));
        event.setStatus(Event.EventStatus.APPROVED);
        return eventRepository.save(event);
    }

    @Transactional
    public Event cancelEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));
        event.setStatus(Event.EventStatus.CANCELLED);
        return eventRepository.save(event);
    }

    @Transactional
    public void registerForEvent(Long eventId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            throw new RuntimeException("Must be logged in to register for events");
        }

        User user = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!event.getStatus().equals(Event.EventStatus.APPROVED)) {
            throw new RuntimeException("Cannot register for non-approved events");
        }

        if (!event.isRegistrationOpen()) {
            throw new RuntimeException("Registration is closed for this event");
        }

        if (!event.hasAvailableSpots()) {
            throw new RuntimeException("Event is full");
        }

        if (user.getRegisteredEvents().contains(event)) {
            throw new RuntimeException("Already registered for this event");
        }

        user.getRegisteredEvents().add(event);
        userRepository.save(user);
    }

    @Transactional
    public void unregisterFromEvent(Long eventId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            throw new RuntimeException("Must be logged in to unregister from events");
        }

        User user = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));

        user.getRegisteredEvents().remove(event);
        userRepository.save(user);
    }

    public boolean isUserRegisteredForEvent(Long eventId, String userEmail) {
        Event event = eventRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Event not found"));
        
        return event.getRegisteredUsers().stream()
            .anyMatch(user -> user.getEmail().equals(userEmail));
    }

    public List<Event> getMyEvents() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            throw new RuntimeException("Must be logged in to view registered events");
        }

        User user = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

        return user.getRegisteredEvents();
    }

    public List<Event> getEventsByOrganizer() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            throw new RuntimeException("Must be logged in to view your events");
        }

        User user = userRepository.findByEmail(auth.getName())
            .orElseThrow(() -> new RuntimeException("User not found"));

        return eventRepository.findByOrganizerId(user.getId());
    }

    public Optional<Event> getEventById(Long eventId) {
        return eventRepository.findById(eventId);
    }

    // Admin methods
    public List<Event> getPendingEvents() {
        return eventRepository.findByStatus(Event.EventStatus.PENDING);
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    @Transactional
    public Event updateEvent(Event event) {
        return eventRepository.save(event);
    }

    @Transactional
    public void deleteEvent(Long eventId) {
        eventRepository.deleteById(eventId);
    }

    public long getTotalEventsCount() {
        return eventRepository.count();
    }

    public long getUpcomingEventsCount() {
        return eventRepository.findUpcomingEvents(LocalDate.now()).size();
    }
}
