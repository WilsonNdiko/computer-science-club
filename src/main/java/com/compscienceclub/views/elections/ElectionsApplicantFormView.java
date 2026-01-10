package com.compscienceclub.views.elections;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;

@PageTitle("Elections Applicant Form")
@Route(value = "electionsapplicantform", layout = MainLayout.class)
public class ElectionsApplicantFormView extends VerticalLayout {
    public ElectionsApplicantFormView() {
        setSizeFull();
        add("Elections Applicant Form");
    }
}