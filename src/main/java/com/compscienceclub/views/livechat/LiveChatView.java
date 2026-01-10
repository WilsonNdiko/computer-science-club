package com.compscienceclub.views.livechat;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;

@PageTitle("Live Chat")
@Route(value = "livechat", layout = MainLayout.class)
public class LiveChatView extends VerticalLayout {
    public LiveChatView() {
        setSizeFull();
        add("Live Chat Page");
    }
}