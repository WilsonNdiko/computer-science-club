package com.compscienceclub.views.resources;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;

@PageTitle("Resources")
@Route(value = "resources", layout = MainLayout.class)
public class ResourcesView extends VerticalLayout {
    public ResourcesView() {
        setSizeFull();
        add("Resources Page");
    }
}