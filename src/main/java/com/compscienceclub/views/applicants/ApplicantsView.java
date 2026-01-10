package com.compscienceclub.views.applicants;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;

@PageTitle("Applicants")
@Route(value = "applicants", layout = MainLayout.class)
public class ApplicantsView extends VerticalLayout {
    public ApplicantsView() {
        setSizeFull();
        add("Applicants Page");
    }
}