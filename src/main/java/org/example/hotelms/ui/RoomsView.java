package org.example.hotelms.ui;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.ValidationException;
import com.vaadin.flow.router.Route;
import org.example.hotelms.models.Room;
import org.example.hotelms.service.RoomService;

@Route("rooms")
public class RoomsView extends VerticalLayout {

    private final RoomService service;
    private final Grid<Room> grid = new Grid<>(Room.class, false);

    // Form fields
    private final TextField id = new TextField("Room #");
    private final TextField typeId = new TextField("Type");
    private final IntegerField capacity = new IntegerField("Capacity");
    private final NumberField baseRate = new NumberField("Base rate");
    private final Checkbox active = new Checkbox("Active");

    // Binder for create/edit
    private final Binder<Room> binder = new Binder<>(Room.class);
    private Room current; // currently edited bean (null means "new")

    public RoomsView(RoomService service) {
        this.service = service;

        // Grid setup
        grid.addColumn(Room::getId).setHeader("Room #").setAutoWidth(true).setSortable(true);
        grid.addColumn(Room::getTypeId).setHeader("Type").setAutoWidth(true);
        grid.addColumn(Room::getCapacity).setHeader("Capacity").setAutoWidth(true);
        grid.addColumn(Room::getBaseRate).setHeader("Base Rate").setAutoWidth(true);
        grid.addColumn(r -> Boolean.TRUE.equals(r.getActive()) ? "Yes" : "No").setHeader("Active");
        grid.setItems(service.findAll());
        grid.setHeight("350px");

        // Bind form fields
        capacity.setMin(0);
        baseRate.setMin(0);

        binder.forField(id)
                .asRequired("Room # is required")
                .bind(Room::getId, Room::setId);
        binder.forField(typeId)
                .asRequired("Type is required")
                .bind(Room::getTypeId, Room::setTypeId);
        binder.forField(capacity)
                .asRequired("Capacity is required")
                .bind(Room::getCapacity, Room::setCapacity);
        binder.forField(baseRate)
                .asRequired("Base rate is required")
                .bind(Room::getBaseRate, Room::setBaseRate);
        binder.forField(active).bind(
                r -> r.getActive() != null ? r.getActive() : Boolean.TRUE,
                Room::setActive
        );

        // Buttons
        Button newBtn = new Button("New", e -> editNew());
        Button saveBtn = new Button("Save", e -> save());
        Button delBtn = new Button("Delete selected", e -> deleteSelected());

        // Selection → edit existing
        grid.asSingleSelect().addValueChangeListener(e -> {
            Room sel = e.getValue();
            if (sel != null) {
                editExisting(sel);
            }
        });

        // Layout
        FormLayout form = new FormLayout(id, typeId, capacity, baseRate, active);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 2)
        );

        add(grid, form, new HorizontalLayout(newBtn, saveBtn, delBtn));
        setSizeFull();

        // Start in "new" mode
        editNew();
    }

    private void editNew() {
        current = new Room();
        binder.readBean(current);
        id.setReadOnly(false); // allow changing ID for new items
        grid.deselectAll();
    }

    private void editExisting(Room r) {
        current = r;
        binder.readBean(current);
        id.setReadOnly(true); // lock ID while editing existing room
    }

    private void save() {
        try {
            // write form fields back to current bean
            binder.writeBean(current);

            // persist
            service.save(current);

            // refresh grid + notify
            grid.setItems(service.findAll());
            Notification.show("Saved", 2500, Notification.Position.TOP_CENTER);

            // stay in edit mode if existing; or reset to new form
            if (id.isReadOnly()) {
                // re-read to ensure UI reflects stored values
                binder.readBean(current);
            } else {
                editNew();
            }
        } catch (ValidationException ve) {
            Notification.show("Fix validation errors", 3000, Notification.Position.MIDDLE);
        } catch (Exception ex) {
            Notification.show("Failed: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
        }
    }

    private void deleteSelected() {
        Room sel = grid.asSingleSelect().getValue();
        if (sel == null) {
            Notification.show("No selection");
            return;
        }
        try {
            service.delete(sel.getId());
            grid.setItems(service.findAll());
            Notification.show("Deleted " + sel.getId());
            editNew();
        } catch (Exception ex) {
            Notification.show("Failed: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
        }
    }
}
