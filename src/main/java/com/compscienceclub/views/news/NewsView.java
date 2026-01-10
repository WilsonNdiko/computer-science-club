package com.compscienceclub.views.news;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.richtexteditor.RichTextEditor;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.compscienceclub.views.MainLayout;
import com.compscienceclub.data.BlogPost;
import com.compscienceclub.services.BlogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.vaadin.flow.component.notification.Notification.Position;

@PageTitle("News & Blogs")
@Route(value = "news", layout = MainLayout.class)
public class NewsView extends VerticalLayout {

    @Autowired
    private BlogService blogService;

    public NewsView() {  // Fix: No "void"
        setSizeFull();

        Grid<BlogPost> grid = new Grid<>(BlogPost.class);
        grid.setColumns("title", "category", "createdDate", "status");
        grid.setItems(blogService.getApprovedPosts());

        Div submitSection = new Div();
        if (isMember()) {
            TextField title = new TextField("Title");
            RichTextEditor content = new RichTextEditor();
            Button submit = new Button("Submit for Approval", e -> {
                blogService.submitPost(title.getValue(), content.getValue(), "General");
                Notification.show("Submitted! Awaiting approval.", 3000, Position.MIDDLE);
                title.clear();
                content.setValue("");
            });
            submitSection.add(title, content, submit);
        } else {
            submitSection.add("Log in to submit posts.");
        }

        add(new H2("Latest Posts"), grid, new H2("Submit New Post"), submitSection);
    }

    private boolean isMember() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName().equals("anonymousUser")) {
            return false;
        }
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_MEMBER") || a.getAuthority().equals("ROLE_ADMIN"));
    }
}