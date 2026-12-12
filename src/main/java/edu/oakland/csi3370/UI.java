package edu.oakland.csi3370;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import edu.oakland.csi3370.equipment.domain.Checkout;
import edu.oakland.csi3370.equipment.domain.Equipment;
import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.Reservation;
import edu.oakland.csi3370.equipment.domain.Role;
import edu.oakland.csi3370.equipment.domain.User;
import edu.oakland.csi3370.equipment.dto.EquipmentAvailability;
import edu.oakland.csi3370.equipment.service.CheckoutService;
import edu.oakland.csi3370.equipment.service.EquipmentService;
import edu.oakland.csi3370.equipment.service.ReservationService;
import javafx.application.Application;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class UI extends Application {

    private static final String ALL_TYPES = "All Types";

    private static class ItemRow {

        private final Long equipmentId;
        private final Long checkoutId;
        private final Long reservationId;
        private final String type;
        private final String name;
        private final String statusText;
        private final boolean available;
        private final boolean returnable;
        private final boolean cancellable;
        private final BooleanProperty selected = new SimpleBooleanProperty(false);

        ItemRow(Long equipmentId, String type, String name, String statusText, boolean available) {
            this(equipmentId, null, null, type, name, statusText, available, false, false);
        }

        ItemRow(Long equipmentId, Long checkoutId, Long reservationId, String type, String name,
                String statusText, boolean available, boolean returnable, boolean cancellable) {
            this.equipmentId = equipmentId;
            this.checkoutId = checkoutId;
            this.reservationId = reservationId;
            this.type = type;
            this.name = name;
            this.statusText = statusText;
            this.available = available;
            this.returnable = returnable;
            this.cancellable = cancellable;
        }

        public Long equipmentId() {
            return equipmentId;
        }

        public Long checkoutId() {
            return checkoutId;
        }

        public Long reservationId() {
            return reservationId;
        }

        public String idText() {
            return String.valueOf(equipmentId);
        }

        public String type() {
            return type;
        }

        public String name() {
            return name;
        }

        public boolean available() {
            return available;
        }

        public boolean returnable() {
            return returnable;
        }

        public boolean cancellable() {
            return cancellable;
        }

        public String statusText() {
            return statusText;
        }

        public BooleanProperty selectedProperty() {
            return selected;
        }
    }

    // constructor injection
    private EquipmentService equipmentService;
    private ReservationService reservationService;
    private CheckoutService checkoutService;
    private List<User> users;

    private final ObservableList<ItemRow> myItems = FXCollections.observableArrayList();
    private final ObservableList<ItemRow> allItems = FXCollections.observableArrayList();
    private final ObservableList<ItemRow> manageItems = FXCollections.observableArrayList();

    private ComboBox<User> userBox;
    private ComboBox<String> filterBox;
    private ComboBox<String> typeBox;
    private Button reserveButton;
    private Button checkoutButton;
    private Button cancelReservationButton;
    private Button returnButton;

    private double measureTextWidth(String value, boolean bold) {
        Text text = new Text(value == null ? "" : value);
        if (bold) {
            text.setStyle("-fx-font-weight: bold;");
        }
        return text.getLayoutBounds().getWidth();
    }

    private <S, T> double fitColumnToHeader(TableColumn<S, T> column) {
        double width = measureTextWidth(column.getText(), true) + 36;
        column.setPrefWidth(width);
        column.setMinWidth(width);
        return width;
    }

    private <S> double fitColumnToLongestItem(TableColumn<S, String> column, List<S> items, Function<S, String> extractor) {
        double maxWidth = measureTextWidth(column.getText(), true);
        for (S item : items) {
            double w = measureTextWidth(extractor.apply(item), false);
            if (w > maxWidth) {
                maxWidth = w;
            }
        }
        double width = maxWidth + 36;
        column.setPrefWidth(width);
        column.setMinWidth(width);
        return width;
    }

    private void lockWidthsWithoutExtraColumn(TableView<?> table, double... baseWidths) {
        table.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        Runnable applyWidths = () -> {
            double totalBase = 0;
            for (double w : baseWidths) {
                totalBase += w;
            }
            double availableWidth = table.getWidth() - 2;
            double extra = Math.max(0, availableWidth - totalBase);

            for (int i = 0; i < table.getColumns().size(); i++) {
                TableColumn<?, ?> col = table.getColumns().get(i);
                double w = baseWidths[i];
                if (i == table.getColumns().size() - 1) {
                    w += extra;
                }
                col.setPrefWidth(w);
            }
        };

        table.widthProperty().addListener((obs, oldW, newW) -> applyWidths.run());
        applyWidths.run();
    }

    private boolean matchesQuery(ItemRow row, String query, boolean includeStatus) {
        if (query == null || query.isBlank()) {
            return true;
        }
        String q = query.trim().toLowerCase();
        boolean typeMatch = row.type().toLowerCase().contains(q);
        boolean nameMatch = row.name().toLowerCase().contains(q);
        boolean statusMatch = includeStatus && row.statusText().toLowerCase().contains(q);
        return typeMatch || nameMatch || statusMatch;
    }

    private TableColumn<ItemRow, String> textColumn(String title, Function<ItemRow, String> extractor) {
        TableColumn<ItemRow, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new SimpleStringProperty(extractor.apply(data.getValue())));
        return column;
    }

    private static String statusLabel(EquipmentStatus status) {
        return switch (status) {
            case AVAILABLE ->
                "Available";
            case RESERVED ->
                "Reserved";
            case CHECKED_OUT ->
                "Checked Out";
            case MAINTENANCE ->
                "Maintenance";
        };
    }

    private User currentUser() {
        return userBox.getValue();
    }

    private List<Checkout> activeCheckoutsForCurrentView(User user) {
        if (user == null) {
            return List.of();
        }
        if (user.getRole() != Role.STAFF) {
            return checkoutService.getUserCheckouts(user.getUserId());
        }

        List<Checkout> allActive = new ArrayList<>();
        List<Long> seenCheckoutIds = new ArrayList<>();
        if (users != null) {
            for (User u : users) {
                for (Checkout c : checkoutService.getUserCheckouts(u.getUserId())) {
                    if (c.isActive() && !seenCheckoutIds.contains(c.getCheckoutId())) {
                        seenCheckoutIds.add(c.getCheckoutId());
                        allActive.add(c);
                    }
                }
            }
        }
        return allActive;
    }

    // ------------------------------------------------------------------ data loading
    /**
     * FR-6 (search by type / available only) and FR-7 (availability shown per
     * item).
     */
    private void loadAllItems() {
        String type = ALL_TYPES.equals(typeBox.getValue()) ? null : typeBox.getValue();
        boolean availableOnly = "Available Items".equals(filterBox.getValue());

        List<ItemRow> rows = new ArrayList<>();
        for (Equipment equipment : equipmentService.searchEquipment(type, availableOnly)) {
            EquipmentAvailability availability = equipmentService.getAvailability(equipment.getEquipmentId());
            ItemRow row = new ItemRow(equipment.getEquipmentId(), equipment.getType(), equipment.getName(),
                    statusLabel(availability.status()), availability.availableForReservation());
            row.selectedProperty().addListener((obs, oldVal, newVal) -> syncActionButtons());
            rows.add(row);
        }
        allItems.setAll(rows);
        syncActionButtons();
    }

    /**
     * Active reservations for the signed-in user, plus active checkouts (all
     * active checkouts across users when signed in as STAFF).
     */
    private void loadMyItems() {
        List<ItemRow> rows = new ArrayList<>();
        User user = currentUser();
        if (user != null) {
            for (Reservation r : reservationService.getUserReservations(user.getUserId())) {
                Equipment e = r.getEquipment();
                ItemRow row = new ItemRow(e.getEquipmentId(), null, r.getReservationId(),
                        e.getType(), e.getName(), "Reserved on " + r.getReservationDate(),
                        false, false, true);
                row.selectedProperty().addListener((obs, oldVal, newVal) -> syncMyItemButtons());
                rows.add(row);
            }
            for (Checkout c : activeCheckoutsForCurrentView(user)) {
                Equipment e = c.getEquipment();
                String borrowerLabel = (user.getRole() == Role.STAFF && c.getUser() != null)
                        ? "Checked out by " + c.getUser().getName() + ", due " + c.getDueDate()
                        : "Checked out, due " + c.getDueDate();
                ItemRow row = new ItemRow(e.getEquipmentId(), c.getCheckoutId(), null,
                        e.getType(), e.getName(), borrowerLabel,
                        false, c.isActive(), false);
                row.selectedProperty().addListener((obs, oldVal, newVal) -> syncMyItemButtons());
                rows.add(row);
            }
        }
        myItems.setAll(rows);
        syncMyItemButtons();
    }

    /**
     * Every item, for the staff-only Manage Equipment tab (FR-5).
     */
    private void loadManageItems() {
        manageItems.setAll(equipmentService.searchEquipment(null, false).stream()
                .map(e -> new ItemRow(e.getEquipmentId(), e.getType(), e.getName(),
                        statusLabel(e.getStatus()), e.isAvailable()))
                .toList());
    }

    private void loadTypeChoices() {
        String previous = typeBox.getValue();
        List<String> types = new ArrayList<>();
        types.add(ALL_TYPES);
        equipmentService.searchEquipment(null, false).stream()
                .map(Equipment::getType)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .forEach(types::add);
        typeBox.getItems().setAll(types);
        typeBox.setValue(types.contains(previous) ? previous : ALL_TYPES);
    }

    private void refreshAll() {
        loadTypeChoices();
        loadAllItems();
        loadMyItems();
        loadManageItems();
    }

    private void syncActionButtons() {
        boolean anySelected = allItems.stream()
                .anyMatch(row -> row.selectedProperty().get());

        boolean anyAvailableSelected = allItems.stream()
                .anyMatch(row -> row.selectedProperty().get()
                        && row.available());

        boolean isStaff = currentUser() != null
                && currentUser().getRole() == Role.STAFF;

        reserveButton.setDisable(!anyAvailableSelected);
        checkoutButton.setDisable(!anySelected || !isStaff);
    }

    private void syncMyItemButtons() {
        if (returnButton != null) {
            boolean anyReturnableSelected = myItems.stream()
                    .anyMatch(row -> row.returnable() && row.selectedProperty().get());
            returnButton.setDisable(!anyReturnableSelected);
        }
        if (cancelReservationButton != null) {
            boolean anyCancellableSelected = myItems.stream()
                    .anyMatch(row -> row.cancellable() && row.selectedProperty().get());
            cancelReservationButton.setDisable(!anyCancellableSelected);
        }
    }

    // ------------------------------------------------------------------ actions
    /**
     * FR-8: reserve every selected item for the signed-in user.
     */
    private void reserveSelected() {
        User user = currentUser();
        List<String> reserved = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        for (ItemRow row : allItems) {
            if (!row.selectedProperty().get()) {
                continue;
            }
            try {
                reservationService.createReservation(user.getUserId(), row.equipmentId());
                reserved.add(row.name());
            } catch (RuntimeException ex) {
                failed.add(row.name() + ": " + ex.getMessage());
            }
        }
        refreshAll();

        StringBuilder message = new StringBuilder();
        if (!reserved.isEmpty()) {
            message.append("Reserved:\n  ").append(String.join("\n  ", reserved));
        }
        if (!failed.isEmpty()) {
            if (message.length() > 0) {
                message.append("\n\n");
            }
            message.append("Could not reserve:\n  ").append(String.join("\n  ", failed));
        }
        showMessage(failed.isEmpty() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                "Reservation", message.toString());
    }

    /**
     * FR-11: cancel every selected reservation for the signed-in user.
     */
    private void cancelSelectedReservations() {
        List<String> cancelled = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        for (ItemRow row : myItems) {
            if (!row.cancellable() || !row.selectedProperty().get()) {
                continue;
            }
            try {
                reservationService.cancelReservation(currentUser().getUserId(), row.reservationId());
                cancelled.add(row.name());
            } catch (RuntimeException ex) {
                failed.add(row.name() + ": " + ex.getMessage());
            }
        }
        refreshAll();

        StringBuilder message = new StringBuilder();
        if (!cancelled.isEmpty()) {
            message.append("Cancelled reservations:\n  ").append(String.join("\n  ", cancelled));
        }
        if (!failed.isEmpty()) {
            if (message.length() > 0) {
                message.append("\n\n");
            }
            message.append("Could not cancel:\n  ").append(String.join("\n  ", failed));
        }
        showMessage(failed.isEmpty() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                "Cancel Reservation", message.toString());
    }

    /**
     * FR-12: check out every selected item to the signed-in user using staff
     * authorization.
     */
    private void checkoutSelected() {

        User staff = currentUser();

        if (staff == null || staff.getRole() != Role.STAFF) {
            showMessage(Alert.AlertType.WARNING,
                    "Unauthorized", "Only staff can check out equipment.");
            return;
        }

        List<String> borrowerChoices = users.stream()
                .filter(u -> u.getRole() == Role.STUDENT
                        || u.getRole() == Role.FACULTY)
                .map(u -> u.getUserId() + " - " + u.getName())
                .toList();

        if (borrowerChoices.isEmpty()) {
            showMessage(Alert.AlertType.WARNING,
                    "Checkout", "No eligible borrowers found.");
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(
                borrowerChoices.get(0), borrowerChoices);

        dialog.setTitle("Checkout Equipment");
        dialog.setHeaderText("Select the borrower");
        dialog.setContentText("Borrower:");

        String selectedBorrower = dialog.showAndWait().orElse(null);

        if (selectedBorrower == null) {
            return;
        }

        Long borrowerId = Long.valueOf(
                selectedBorrower.split(" - ", 2)[0]);

        Long staffId = staff.getUserId();

        List<String> checkedOut = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        for (ItemRow row : allItems) {
            if (!row.selectedProperty().get()) {
                continue;
            }
            try {
                checkoutService.checkoutEquipment(staffId, borrowerId, row.equipmentId());
                checkedOut.add(row.name());
            } catch (RuntimeException ex) {
                failed.add(row.name() + ": " + ex.getMessage());
            }
        }
        refreshAll();

        StringBuilder message = new StringBuilder();
        if (!checkedOut.isEmpty()) {
            message.append("Checked out:\n  ").append(String.join("\n  ", checkedOut));
        }
        if (!failed.isEmpty()) {
            if (message.length() > 0) {
                message.append("\n\n");
            }
            message.append("Could not check out:\n  ").append(String.join("\n  ", failed));
        }
        showMessage(failed.isEmpty() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                "Checkout", message.toString());
    }

    /**
     * FR-14: return every selected checked-out item via staff checkout service.
     */
    private void returnSelected() {
        User user = currentUser();
        Long actorId = user == null ? null : user.getUserId();
        List<String> returned = new ArrayList<>();
        List<String> failed = new ArrayList<>();

        for (ItemRow row : myItems) {
            if (!row.returnable() || !row.selectedProperty().get()) {
                continue;
            }
            try {
                checkoutService.returnEquipment(actorId, row.checkoutId());
                returned.add(row.name());
            } catch (RuntimeException ex) {
                failed.add(row.name() + ": " + ex.getMessage());
            }
        }
        refreshAll();

        StringBuilder message = new StringBuilder();
        if (!returned.isEmpty()) {
            message.append("Returned:\n  ").append(String.join("\n  ", returned));
        }
        if (!failed.isEmpty()) {
            if (message.length() > 0) {
                message.append("\n\n");
            }
            message.append("Could not return:\n  ").append(String.join("\n  ", failed));
        }
        showMessage(failed.isEmpty() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                "Return Equipment", message.toString());
    }

    private void showMessage(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // ------------------------------------------------------------------ tabs
    private VBox buildMyItemsContent(TextField searchField) {
        FilteredList<ItemRow> filteredMyItems = new FilteredList<>(myItems, row -> true);
        searchField.textProperty().addListener((obs, oldText, newText)
                -> filteredMyItems.setPredicate(row -> matchesQuery(row, newText, false)));

        TableView<ItemRow> myItemsTable = new TableView<>(filteredMyItems);
        myItemsTable.setEditable(true);
        myItemsTable.setPlaceholder(new Label("You have no reservations or checkouts."));

        TableColumn<ItemRow, Boolean> selectCol = new TableColumn<>("Select");
        selectCol.setCellValueFactory(data -> data.getValue().selectedProperty());
        selectCol.setCellFactory(col -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setOnAction(e -> {
                    ItemRow row = getTableRow() == null ? null : getTableRow().getItem();
                    if (row != null && (row.returnable() || row.cancellable())) {
                        row.selectedProperty().set(checkBox.isSelected());
                    }
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                ItemRow row = getTableRow().getItem();
                if (!row.returnable() && !row.cancellable()) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(Boolean.TRUE.equals(item));
                    setGraphic(checkBox);
                }
            }
        });
        double selectW = fitColumnToHeader(selectCol);

        TableColumn<ItemRow, String> myTypeCol = textColumn("Item Type", ItemRow::type);
        double myTypeW = fitColumnToLongestItem(myTypeCol, manageItems, ItemRow::type);

        TableColumn<ItemRow, String> myNameCol = textColumn("Name", ItemRow::name);
        double myNameW = fitColumnToLongestItem(myNameCol, manageItems, ItemRow::name);

        TableColumn<ItemRow, String> myStatusCol = textColumn("Status", ItemRow::statusText);
        double myStatusW = measureTextWidth("Checked out by Alice Student, due 2026-12-31", false) + 36;

        myItemsTable.getColumns().addAll(selectCol, myTypeCol, myNameCol, myStatusCol);
        lockWidthsWithoutExtraColumn(myItemsTable, selectW, myTypeW, myNameW, myStatusW);
        VBox.setVgrow(myItemsTable, Priority.ALWAYS);

        cancelReservationButton = new Button("Cancel Reservation");
        cancelReservationButton.setDisable(true);
        cancelReservationButton.setOnAction(e -> cancelSelectedReservations());

        returnButton = new Button("Return Selected Items");
        returnButton.setDisable(true);
        returnButton.setOnAction(e -> returnSelected());

        HBox bottomBar = new HBox(8, cancelReservationButton, returnButton);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        VBox content = new VBox(8, myItemsTable, bottomBar);
        content.setPadding(new Insets(10));
        return content;
    }

    private VBox buildViewItemsContent(TextField searchField) {
        FilteredList<ItemRow> filteredAllItems = new FilteredList<>(allItems, row -> true);
        Runnable applySearch = () -> {
            String query = searchField.getText();
            filteredAllItems.setPredicate(row -> matchesQuery(row, query, true));
        };
        searchField.textProperty().addListener((obs, oldText, newText) -> applySearch.run());

        filterBox = new ComboBox<>(FXCollections.observableArrayList("All Items", "Available Items"));
        filterBox.setValue("All Items");
        filterBox.setOnAction(e -> loadAllItems());

        typeBox = new ComboBox<>();
        typeBox.setOnAction(e -> {
            if (typeBox.getValue() != null) {
                loadAllItems();
            }
        });

        TableView<ItemRow> allItemsTable = new TableView<>(filteredAllItems);
        allItemsTable.setEditable(true);
        allItemsTable.setPlaceholder(new Label("No equipment matches this filter."));

        TableColumn<ItemRow, Boolean> selectCol = new TableColumn<>("Select");
        selectCol.setCellValueFactory(data -> data.getValue().selectedProperty());
        selectCol.setCellFactory(col -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();

            {

                checkBox.setOnAction(e -> {
                    ItemRow row = getTableRow() == null ? null : getTableRow().getItem();

                    if (row != null && (row.available()
                            || (currentUser() != null
                            && currentUser().getRole() == Role.STAFF
                            && "Reserved".equals(row.statusText())))) {

                        row.selectedProperty().set(checkBox.isSelected());
                    }
                });

            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }
                ItemRow row = getTableRow().getItem();
                if (!row.available()
                        && !(currentUser() != null
                        && currentUser().getRole() == Role.STAFF
                        && "Reserved".equals(row.statusText()))) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(Boolean.TRUE.equals(item));
                    setGraphic(checkBox);
                }
            }
        });
        double selectW = fitColumnToHeader(selectCol);

        TableColumn<ItemRow, String> allTypeCol = textColumn("Item Type", ItemRow::type);
        double allTypeW = fitColumnToLongestItem(allTypeCol, manageItems, ItemRow::type);

        TableColumn<ItemRow, String> allNameCol = textColumn("Name", ItemRow::name);
        double allNameW = fitColumnToLongestItem(allNameCol, manageItems, ItemRow::name);

        TableColumn<ItemRow, String> statusCol = textColumn("Status", ItemRow::statusText);
        double statusW = measureTextWidth("Checked Out", false) + 36;

        allItemsTable.getColumns().addAll(selectCol, allTypeCol, allNameCol, statusCol);
        lockWidthsWithoutExtraColumn(allItemsTable, selectW, allTypeW, allNameW, statusW);
        VBox.setVgrow(allItemsTable, Priority.ALWAYS);

        reserveButton = new Button("Reserve Selected Items");
        reserveButton.setDisable(true);
        reserveButton.setOnAction(e -> reserveSelected());

        checkoutButton = new Button("Checkout Selected Items");
        checkoutButton.setDisable(true);
        checkoutButton.setOnAction(e -> checkoutSelected());

        HBox filterBar = new HBox(8, new Label("Filter:"), filterBox, new Label("Type:"), typeBox);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        HBox bottomBar = new HBox(8, checkoutButton, reserveButton);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        VBox content = new VBox(8, filterBar, allItemsTable, bottomBar);
        content.setPadding(new Insets(10));
        return content;
    }

    /**
     * FR-5: staff add and update equipment.
     */
    private VBox buildManageContent() {
        TableView<ItemRow> table = new TableView<>(manageItems);
        TableColumn<ItemRow, String> idCol = textColumn("ID", ItemRow::idText);
        TableColumn<ItemRow, String> typeCol = textColumn("Item Type", ItemRow::type);
        TableColumn<ItemRow, String> nameCol = textColumn("Name", ItemRow::name);
        TableColumn<ItemRow, String> statusCol = textColumn("Status", ItemRow::statusText);
        table.getColumns().addAll(idCol, typeCol, nameCol, statusCol);
        lockWidthsWithoutExtraColumn(table,
                measureTextWidth("0000", true) + 36,
                fitColumnToLongestItem(typeCol, manageItems, ItemRow::type),
                fitColumnToLongestItem(nameCol, manageItems, ItemRow::name),
                measureTextWidth("Checked Out", false) + 36);
        VBox.setVgrow(table, Priority.ALWAYS);

        TextField idField = new TextField();
        idField.setPromptText("e.g. 109");
        TextField nameField = new TextField();
        TextField typeField = new TextField();
        ComboBox<EquipmentStatus> statusField = new ComboBox<>(
                FXCollections.observableArrayList(EquipmentStatus.AVAILABLE, EquipmentStatus.MAINTENANCE));
        statusField.setValue(EquipmentStatus.AVAILABLE);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldRow, row) -> {
            if (row == null) {
                return;
            }
            idField.setText(row.idText());
            nameField.setText(row.name());
            typeField.setText(row.type());
            statusField.setValue(equipmentService.getEquipment(row.equipmentId()).getStatus());
        });

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> runStaffAction("Equipment added", ()
                -> equipmentService.addEquipment(currentUser().getUserId(), parseId(idField.getText()),
                        nameField.getText(), typeField.getText(), statusField.getValue())));

        Button updateButton = new Button("Update");
        updateButton.setOnAction(e -> runStaffAction("Equipment updated", ()
                -> equipmentService.updateEquipment(currentUser().getUserId(), parseId(idField.getText()),
                        nameField.getText(), typeField.getText(), statusField.getValue())));

        Button clearButton = new Button("Clear");
        clearButton.setOnAction(e -> {
            table.getSelectionModel().clearSelection();
            idField.clear();
            nameField.clear();
            typeField.clear();
            statusField.setValue(EquipmentStatus.AVAILABLE);
        });

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(6);
        form.addRow(0, new Label("ID:"), idField, new Label("Name:"), nameField);
        form.addRow(1, new Label("Type:"), typeField, new Label("Status:"), statusField);

        HBox buttons = new HBox(8, addButton, updateButton, clearButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox content = new VBox(8, table, form, buttons);
        content.setPadding(new Insets(10));
        return content;
    }

    private Long parseId(String text) {
        try {
            return Long.valueOf(text.trim());
        } catch (NumberFormatException | NullPointerException ex) {
            throw new IllegalArgumentException("ID must be a whole number");
        }
    }

    private void runStaffAction(String successMessage, Runnable action) {
        try {
            action.run();
            refreshAll();
            showMessage(Alert.AlertType.INFORMATION, "Manage Equipment", successMessage);
        } catch (RuntimeException ex) {
            showMessage(Alert.AlertType.ERROR, "Manage Equipment", ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ window
    @Override
    public void init() {
        EquipmentReservationApplication app = EquipmentReservationApplication.withSampleData();
        equipmentService = app.getEquipmentService();
        reservationService = app.getReservationService();
        checkoutService = app.getCheckoutService();
        users = app.getUsers();
    }

    @Override
    public void start(Stage stage) {
        TextField searchField = new TextField();
        searchField.setPromptText("Search for items...");
        searchField.setPrefWidth(200);

        userBox = new ComboBox<>(FXCollections.observableArrayList(users));
        userBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.getName() + " (" + user.getRole() + ")";
            }

            @Override
            public User fromString(String text) {
                return null;
            }
        });
        userBox.setValue(userBox.getItems().get(0));

        loadManageItems();

        Tab myItemsTab = new Tab("My Items", buildMyItemsContent(searchField));
        myItemsTab.setClosable(false);

        Tab viewItemsTab = new Tab("View Items", buildViewItemsContent(searchField));
        viewItemsTab.setClosable(false);

        Tab manageTab = new Tab("Manage Equipment", buildManageContent());
        manageTab.setClosable(false);

        TabPane tabPane = new TabPane(myItemsTab, viewItemsTab, manageTab);

        Runnable applyUserRole = () -> {
            boolean staff = currentUser() != null && currentUser().getRole() == Role.STAFF;
            manageTab.setDisable(!staff);
            if (!staff && tabPane.getSelectionModel().getSelectedItem() == manageTab) {
                tabPane.getSelectionModel().select(viewItemsTab);
            }
            refreshAll();
            syncActionButtons();
        };
        userBox.setOnAction(e -> applyUserRole.run());

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (oldTab != newTab) {
                searchField.clear();
            }
        });

        refreshAll();
        applyUserRole.run();

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(8, new Label("Signed in as:"), userBox, spacer, searchField);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        stage.setTitle("Campus Equipment Reservation System");
        stage.setResizable(true);
        stage.setFullScreenExitHint("");
        stage.setScene(new Scene(root, 800, 500));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
