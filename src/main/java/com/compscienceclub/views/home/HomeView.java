package com.compscienceclub.views.home;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;

@PageTitle("Home")

@Route(value = "home", layout = MainLayout.class)
public class HomeView extends VerticalLayout {
    public HomeView() {  // Fix: No "void"
        setSizeFull();
        add("Welcome Home!");
    }
}