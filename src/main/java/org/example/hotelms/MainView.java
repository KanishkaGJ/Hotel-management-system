package org.example.hotelms;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.example.hotelms.ui.RoomsView;

@Route("")
public class MainView extends VerticalLayout {
    public MainView() {
        add(new H1("Hotel PMS"));
        add(new RouterLink("Rooms", RoomsView.class));
    }
}
