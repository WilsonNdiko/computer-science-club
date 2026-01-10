package com.compscienceclub.views.pastpapers;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;

@PageTitle("Past Papers")
@Route(value = "pastpapers", layout = MainLayout.class)
public class PastPapersView extends VerticalLayout {
    public PastPapersView() {
        // Fix: No "void"
        setSizeFull();
        add("Past Papers Gallery");


    }
}