package com.compscienceclub.views;

import com.compscienceclub.views.home.HomeView;
import com.compscienceclub.views.news.NewsView;
import com.compscienceclub.views.events.EventsView;
import com.compscienceclub.views.pastpapers.PastPapersView;
import com.compscienceclub.views.elections.ElectionsApplicantFormView;
import com.compscienceclub.views.applicants.ApplicantsView;
import com.compscienceclub.views.resources.ResourcesView;
import com.compscienceclub.views.livechat.LiveChatView;
import com.compscienceclub.views.admin.AdminDashboardView;
import com.compscienceclub.views.memberregistration.MemberRegistrationView;
import com.compscienceclub.views.auth.LoginView;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.Theme;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;


public class MainLayout extends AppLayout {

    private final VerticalLayout nav = new VerticalLayout(); // keep nav as a field

    public MainLayout() {
        // Header
        H1 title = new H1("Compsci Club Portal");
        DrawerToggle toggle = new DrawerToggle();
        HorizontalLayout header = new HorizontalLayout(toggle, title);
        header.setWidthFull();
        header.setAlignItems(Alignment.CENTER);

        // Static routes
        nav.add(new RouterLink("Home", HomeView.class));
        nav.add(new RouterLink("News", NewsView.class));
        nav.add(new RouterLink("Events", EventsView.class));
        nav.add(new RouterLink("Past Papers", PastPapersView.class));
        nav.add(new RouterLink("Elections", ElectionsApplicantFormView.class));
        nav.add(new RouterLink("Apply for Position", ApplicantsView.class));
        nav.add(new RouterLink("Resources", ResourcesView.class));
        nav.add(new RouterLink("Live Chat", LiveChatView.class));

        addToDrawer(nav);
        addToNavbar(header);
    }

    @Override
    protected void afterNavigation() {
        super.afterNavigation();

        // Clear any dynamic items before re-adding (to avoid duplicates)
        nav.getChildren()
                .filter(component -> component instanceof RouterLink link &&
                        (link.getText().equals("Admin Dashboard") ||
                                link.getText().equals("Register") ||
                                link.getText().equals("Login")))
                .toList() // collect first to avoid concurrent modification
                .forEach(nav::remove);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || auth.getName().equals("anonymousUser")) {
            nav.add(new RouterLink("Register", MemberRegistrationView.class));
            nav.add(new RouterLink("Login", LoginView.class));
        } else if (auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            nav.add(new RouterLink("Admin Dashboard", AdminDashboardView.class));
            nav.add(new Button("Logout", e -> getUI().ifPresent(ui -> ui.getPage().reload())));
        }
    }
}
