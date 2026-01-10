package com.compscienceclub.views.events;

import com.compscienceclub.data.Event;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;

import java.time.format.DateTimeFormatter;

public class EventsViewCard extends ListItem {

    private Event event;
    private EventRegistrationHandler registrationHandler;
    private EventViewHandler viewHandler;

    public EventsViewCard(Event event, EventRegistrationHandler registrationHandler, EventViewHandler viewHandler) {
        this.event = event;
        this.registrationHandler = registrationHandler;
        this.viewHandler = viewHandler;

        // Basic styling using CSS classes
        getStyle().set("background-color", "var(--lumo-contrast-5pct)");
        getStyle().set("padding", "var(--lumo-space-m)");
        getStyle().set("border-radius", "var(--lumo-border-radius-l)");
        getStyle().set("display", "flex");
        getStyle().set("flex-direction", "column");
        getStyle().set("gap", "var(--lumo-space-m)");

        // Image section
        Div imageDiv = new Div();
        imageDiv.getStyle().set("background-color", "var(--lumo-contrast)");
        imageDiv.getStyle().set("display", "flex");
        imageDiv.getStyle().set("align-items", "center");
        imageDiv.getStyle().set("justify-content", "center");
        imageDiv.getStyle().set("margin-bottom", "var(--lumo-space-m)");
        imageDiv.getStyle().set("overflow", "hidden");
        imageDiv.getStyle().set("border-radius", "var(--lumo-border-radius-m)");
        imageDiv.getStyle().set("width", "100%");
        imageDiv.getStyle().set("height", "160px");

        Image image = new Image();
        image.setWidth("100%");
        image.setSrc(event.getImageUrl() != null ? event.getImageUrl() : "/images/empty-plant.png");
        image.setAlt(event.getTitle());

        imageDiv.add(image);

        // Event title
        Span header = new Span();
        header.getStyle().set("font-size", "var(--lumo-font-size-xl)");
        header.getStyle().set("font-weight", "600");
        header.setText(event.getTitle());

        // Event details
        Div detailsDiv = new Div();
        detailsDiv.getStyle().set("margin-top", "var(--lumo-space-s)");
        detailsDiv.getStyle().set("margin-bottom", "var(--lumo-space-s)");

        // Date and time
        Span dateTime = new Span();
        dateTime.getStyle().set("font-size", "var(--lumo-font-size-s)");
        dateTime.getStyle().set("color", "var(--lumo-secondary-text-color)");
        dateTime.setText(event.getEventDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")) + " at " + 
                        event.getEventTime().format(DateTimeFormatter.ofPattern("h:mm a")));
        detailsDiv.add(dateTime);

        // Location
        Span location = new Span();
        location.getStyle().set("font-size", "var(--lumo-font-size-s)");
        location.getStyle().set("color", "var(--lumo-secondary-text-color)");
        location.setText(event.getLocation());
        detailsDiv.add(location);

        // Description
        Paragraph description = new Paragraph(
                truncateText(event.getDescription(), 100));
        description.getStyle().set("margin-top", "var(--lumo-space-m)");
        description.getStyle().set("margin-bottom", "var(--lumo-space-m)");

        // Category badge
        if (event.getCategory() != null && !event.getCategory().trim().isEmpty()) {
            Span badge = new Span();
            badge.getElement().setAttribute("theme", "badge");
            badge.setText(event.getCategory());
            detailsDiv.add(badge);
        }

        // Event status
        Span statusBadge = new Span();
        statusBadge.getElement().setAttribute("theme", "badge " + getStatusTheme(event.getStatus()));
        statusBadge.setText(event.getStatus().getDisplayName());
        statusBadge.getStyle().set("margin-top", "var(--lumo-space-s)");
        detailsDiv.add(statusBadge);

        // Action buttons
        Div buttonDiv = new Div();
        buttonDiv.getStyle().set("display", "flex");
        buttonDiv.getStyle().set("justify-content", "space-between");
        buttonDiv.getStyle().set("gap", "var(--lumo-space-s)");
        buttonDiv.getStyle().set("margin-top", "var(--lumo-space-m)");

        // Registration button
        Button registerButton = createRegisterButton();
        buttonDiv.add(registerButton);

        // View details button
        Button viewButton = new Button("View Details", e -> {
            if (viewHandler != null) {
                viewHandler.onViewDetails(event);
            }
        });
        viewButton.getStyle().set("background-color", "var(--lumo-contrast)");
        viewButton.getStyle().set("color", "var(--lumo-primary-text-color)");
        buttonDiv.add(viewButton);

        add(imageDiv, header, detailsDiv, description, buttonDiv);
    }

    private Button createRegisterButton() {
        Button registerButton = new Button();
        
        if (registrationHandler != null && registrationHandler.canUserRegister(event)) {
            if (registrationHandler.isUserRegistered(event)) {
                registerButton.setText("Registered ✓");
                registerButton.setEnabled(false);
                registerButton.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
            } else if (event.hasAvailableSpots()) {
                registerButton.setText("Register");
                registerButton.addClickListener(e -> {
                    try {
                        registrationHandler.onRegister(event);
                        showNotification("Successfully registered for the event!", NotificationVariant.LUMO_SUCCESS);
                        // Refresh the card to show updated state
                        if (viewHandler != null) {
                            viewHandler.onRefresh();
                        }
                    } catch (Exception ex) {
                        showNotification("Registration failed: " + ex.getMessage(), NotificationVariant.LUMO_ERROR);
                    }
                });
            } else {
                registerButton.setText("Event Full");
                registerButton.setEnabled(false);
                registerButton.getStyle().set("background-color", "var(--lumo-error-color)");
                registerButton.getStyle().set("color", "white");
            }
        } else {
            registerButton.setText("Login to Register");
            registerButton.setEnabled(false);
            registerButton.getStyle().set("background-color", "var(--lumo-contrast)");
            registerButton.getStyle().set("color", "var(--lumo-primary-text-color)");
        }

        return registerButton;
    }

    private String getStatusTheme(Event.EventStatus status) {
        return switch (status) {
            case APPROVED -> "success";
            case PENDING -> "warning";
            case CANCELLED -> "error";
            case COMPLETED -> "contrast";
            default -> "default";
        };
    }

    private String truncateText(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void showNotification(String message, NotificationVariant variant) {
        Notification notification = new Notification(message);
        notification.addThemeVariants(variant);
        notification.setDuration(3000);
        notification.setPosition(Position.TOP_CENTER);
        notification.open();
    }

    // Interfaces for event handling
    public interface EventRegistrationHandler {
        void onRegister(Event event);
        boolean isUserRegistered(Event event);
        boolean canUserRegister(Event event);
    }

    public interface EventViewHandler {
        void onViewDetails(Event event);
        default void onRefresh() {} // Optional refresh method
    }
}
