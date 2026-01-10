package com.compscienceclub.views.admin;

import com.compscienceclub.views.MainLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@PageTitle("Admin Dashboard")
@Route(value = "admin", layout = MainLayout.class)
@RolesAllowed("ROLE_ADMIN")
public class AdminDashboardView extends VerticalLayout {
    public AdminDashboardView() {
        setSizeFull();
        Div description = new Div();
        description.setText("Manage users and approvals.");
        add(new H2("Admin Dashboard"), description);
    }

}
