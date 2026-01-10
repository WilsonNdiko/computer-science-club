package com.compscienceclub.views.events;

import com.compscienceclub.data.Event;
import com.compscienceclub.data.User;
import com.compscienceclub.services.EventService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;

import jakarta.annotation.security.PermitAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@PageTitle("Events")
@Route(value = "events", layout = MainLayout.class)
@PermitAll
public class EventsView extends VerticalLayout {

    @Autowired
    private EventService eventService;

    private Div eventsGrid;
    private ComboBox<String> categoryFilter;
    private DatePicker dateFilter;
    private Button createEventButton;
    private Button refreshButton;

    public EventsView() {
        setSizeFull();
        getStyle().set("padding", "var(--lumo-space-m)");

        // Header
        H2 header = new H2("Club Events");
        header.getStyle().set("margin-bottom", "var(--lumo-space-l)");

        // Filter controls
        HorizontalLayout filterLayout = createFilterLayout();

        // Create event button (for authenticated users)
        createEventButton = new Button("Create Event", e -> openCreateEventDialog());
        createEventButton.getStyle().set("background-color", "var(--lumo-primary-color)");
        createEventButton.getStyle().set("color", "white");
        
        // Refresh button
        refreshButton = new Button("Refresh", e -> loadEvents());
        refreshButton.getStyle().set("background-color", "var(--lumo-contrast)");
        refreshButton.getStyle().set("color", "var(--lumo-primary-text-color)");

        // Buttons layout
        HorizontalLayout buttonsLayout = new HorizontalLayout(createEventButton, refreshButton);
        buttonsLayout.getStyle().set("gap", "var(--lumo-space-s)");
        buttonsLayout.getStyle().set("margin-bottom", "var(--lumo-space-l)");

        // Events grid
        eventsGrid = new Div();
        eventsGrid.getStyle().set("display", "grid");
        eventsGrid.getStyle().set("grid-template-columns", "repeat(auto-fill, minmax(350px, 1fr))");
        eventsGrid.getStyle().set("gap", "var(--lumo-space-m)");

        add(header, filterLayout, buttonsLayout, eventsGrid);

        // Check authentication and load initial events
        updateUIForAuthentication();
        loadEvents();
    }

    private HorizontalLayout createFilterLayout() {
        HorizontalLayout filterLayout = new HorizontalLayout();
        filterLayout.getStyle().set("gap", "var(--lumo-space-s)");
        filterLayout.getStyle().set("margin-bottom", "var(--lumo-space-l)");
        filterLayout.getStyle().set("align-items", "end");

        // Category filter
        categoryFilter = new ComboBox<>("Category");
        categoryFilter.setItems("Workshop", "Seminar", "Competition", "Social", "Meeting", "Other");
        categoryFilter.setPlaceholder("All Categories");
        categoryFilter.addValueChangeListener(e -> loadEvents());

        // Date filter
        dateFilter = new DatePicker("Date Range");
        dateFilter.setPlaceholder("Filter by date");
        dateFilter.addValueChangeListener(e -> loadEvents());

        // Filter info
        Span filterInfo = new Span("Use filters to find specific events");
        filterInfo.getStyle().set("color", "var(--lumo-secondary-text-color)");
        filterInfo.getStyle().set("font-size", "var(--lumo-font-size-s)");

        filterLayout.add(categoryFilter, dateFilter, filterInfo);
        return filterLayout;
    }

    private void updateUIForAuthentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAuthenticated = auth != null && !auth.getName().equals("anonymousUser");
        
        createEventButton.setVisible(isAuthenticated);
        
        // Add welcome message for authenticated users
        if (isAuthenticated) {
            Span welcomeMessage = new Span("Welcome back, " + auth.getName() + "!");
            welcomeMessage.getStyle().set("color", "var(--lumo-success-color)");
            welcomeMessage.getStyle().set("font-weight", "600");
            add(welcomeMessage);
        }
    }

    private void loadEvents() {
        try {
            List<Event> events = getFilteredEvents();
            eventsGrid.removeAll();
            
            if (events.isEmpty()) {
                Div noEventsDiv = new Div();
                noEventsDiv.add("No events found matching your criteria.");
                noEventsDiv.getStyle().set("text-align", "center");
                noEventsDiv.getStyle().set("padding", "var(--lumo-space-xl)");
                noEventsDiv.getStyle().set("color", "var(--lumo-secondary-text-color)");
                eventsGrid.add(noEventsDiv);
                return;
            }

            // Create event cards
            for (Event event : events) {
                EventsViewCard card = new EventsViewCard(
                    event,
                    createEventRegistrationHandler(),
                    createEventViewHandler()
                );
                eventsGrid.add(card);
            }

        } catch (Exception e) {
            showNotification("Error loading events: " + e.getMessage(), NotificationVariant.LUMO_ERROR);
        }
    }

    private List<Event> getFilteredEvents() {
        List<Event> allEvents = eventService.getUpcomingEvents();
        
        // Apply category filter
        String selectedCategory = categoryFilter.getValue();
        if (selectedCategory != null && !selectedCategory.trim().isEmpty()) {
            allEvents = allEvents.stream()
                .filter(event -> selectedCategory.equals(event.getCategory()))
                .collect(Collectors.toList());
        }
        
        // Apply date filter
        LocalDate selectedDate = dateFilter.getValue();
        if (selectedDate != null) {
            allEvents = allEvents.stream()
                .filter(event -> event.getEventDate().equals(selectedDate))
                .collect(Collectors.toList());
        }
        
        return allEvents;
    }

    private EventsViewCard.EventRegistrationHandler createEventRegistrationHandler() {
        return new EventsViewCard.EventRegistrationHandler() {
            @Override
            public void onRegister(Event event) {
                try {
                    eventService.registerForEvent(event.getId());
                    showNotification("Successfully registered for " + event.getTitle(), NotificationVariant.LUMO_SUCCESS);
                } catch (Exception e) {
                    throw new RuntimeException("Registration failed: " + e.getMessage());
                }
            }

            @Override
            public boolean isUserRegistered(Event event) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth == null || auth.getName().equals("anonymousUser")) {
                    return false;
                }
                return eventService.isUserRegisteredForEvent(event.getId(), auth.getName());
            }

            @Override
            public boolean canUserRegister(Event event) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                return auth != null && !auth.getName().equals("anonymousUser") && 
                       event.getStatus() == Event.EventStatus.APPROVED && event.isRegistrationOpen();
            }
        };
    }

    private EventsViewCard.EventViewHandler createEventViewHandler() {
        return new EventsViewCard.EventViewHandler() {
            @Override
            public void onViewDetails(Event event) {
                // Navigate to event details view (we'll create this later)
                UI.getCurrent().navigate("events/" + event.getId());
            }

            @Override
            public void onRefresh() {
                loadEvents(); // Refresh the events grid when registration changes
            }
        };
    }

    private void openCreateEventDialog() {
        // This will be implemented later when we create the EventForm component
        showNotification("Event creation dialog will be implemented next", NotificationVariant.LUMO_CONTRAST);
    }

    private void showNotification(String message, NotificationVariant variant) {
        Notification notification = new Notification(message);
        notification.addThemeVariants(variant);
        notification.setDuration(3000);
        notification.setPosition(Position.TOP_CENTER);
        notification.open();
    }
}
