package edu.oakland.csi3370;

import java.util.List;
import java.util.function.Function;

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
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class UI extends Application {

    private static class ItemRow {

        private final String type;
        private final String name;
        private final boolean available;
        private final BooleanProperty selected = new SimpleBooleanProperty(false);

        ItemRow(String type, String name, boolean available) {
            this.type = type;
            this.name = name;
            this.available = available;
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

        public String statusText() {
            return available ? "Available" : "In Use";
        }

        public BooleanProperty selectedProperty() {
            return selected;
        }
    }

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

    @Override
    public void start(Stage stage) {
        TextField searchField = new TextField();
        searchField.setPromptText("Search for items...");
        searchField.setPrefWidth(200);

        // --- My Items Tab ---
        ObservableList<ItemRow> myItems = FXCollections.observableArrayList(
                new ItemRow("Camera", "Sony FX3 Cinema Camera", false),
                new ItemRow("Laptop", "MacBook Pro 16\" M3 Max", false)
        );
        FilteredList<ItemRow> filteredMyItems = new FilteredList<>(myItems, row -> true);

        TableView<ItemRow> myItemsTable = new TableView<>(filteredMyItems);

        TableColumn<ItemRow, String> myTypeCol = new TableColumn<>("Item Type");
        myTypeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type()));
        double myTypeW = fitColumnToLongestItem(myTypeCol, myItems, ItemRow::type);

        TableColumn<ItemRow, String> myNameCol = new TableColumn<>("Name");
        myNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));
        double myNameW = fitColumnToLongestItem(myNameCol, myItems, ItemRow::name);

        myItemsTable.getColumns().addAll(myTypeCol, myNameCol);
        lockWidthsWithoutExtraColumn(myItemsTable, myTypeW, myNameW);
        VBox.setVgrow(myItemsTable, Priority.ALWAYS);

        VBox myItemsContent = new VBox(8, myItemsTable);
        myItemsContent.setPadding(new Insets(10));

        // --- View Items Tab ---
        ObservableList<ItemRow> allItems = FXCollections.observableArrayList(
                new ItemRow("Camera", "Canon EOS R5", true),
                new ItemRow("Camera", "Sony A7 IV", false),
                new ItemRow("Mic", "Shure SM7B", true),
                new ItemRow("Mic", "Rode NTG5 Shotgun", false),
                new ItemRow("Laptop", "Dell XPS 15", true),
                new ItemRow("Laptop", "ThinkPad X1 Carbon", false)
        );

        FilteredList<ItemRow> filteredAllItems = new FilteredList<>(allItems, row -> true);

        ComboBox<String> filterBox = new ComboBox<>(
                FXCollections.observableArrayList("All Items", "Available Items")
        );
        filterBox.setValue("All Items");

        Runnable updateAllItemsPredicate = () -> {
            boolean onlyAvailable = "Available Items".equals(filterBox.getValue());
            String query = searchField.getText();
            filteredAllItems.setPredicate(row -> {
                if (onlyAvailable && !row.available()) {
                    return false;
                }
                return matchesQuery(row, query, true);
            });
        };

        filterBox.setOnAction(e -> updateAllItemsPredicate.run());
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            filteredMyItems.setPredicate(row -> matchesQuery(row, newText, false));
            updateAllItemsPredicate.run();
        });

        updateAllItemsPredicate.run();

        TableView<ItemRow> allItemsTable = new TableView<>(filteredAllItems);
        allItemsTable.setEditable(true);

        TableColumn<ItemRow, Boolean> selectCol = new TableColumn<>("Select");
        selectCol.setCellValueFactory(data -> data.getValue().selectedProperty());
        selectCol.setCellFactory(col -> new TableCell<>() {
            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setOnAction(e -> {
                    ItemRow row = getTableRow() == null ? null : getTableRow().getItem();
                    if (row != null && row.available()) {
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
                if (!row.available()) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(Boolean.TRUE.equals(item));
                    setGraphic(checkBox);
                }
            }
        });
        double selectW = fitColumnToHeader(selectCol);

        TableColumn<ItemRow, String> allTypeCol = new TableColumn<>("Item Type");
        allTypeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().type()));
        double allTypeW = fitColumnToLongestItem(allTypeCol, allItems, ItemRow::type);

        TableColumn<ItemRow, String> allNameCol = new TableColumn<>("Name");
        allNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().name()));
        double allNameW = fitColumnToLongestItem(allNameCol, allItems, ItemRow::name);

        TableColumn<ItemRow, String> statusCol = new TableColumn<>("Checked Out Status");
        statusCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().statusText()));
        double statusW = fitColumnToLongestItem(statusCol, allItems, ItemRow::statusText);

        allItemsTable.getColumns().addAll(selectCol, allTypeCol, allNameCol, statusCol);
        lockWidthsWithoutExtraColumn(allItemsTable, selectW, allTypeW, allNameW, statusW);
        VBox.setVgrow(allItemsTable, Priority.ALWAYS);

        Button checkoutButton = new Button("Checkout Items");
        checkoutButton.setDisable(true);

        Runnable syncCheckoutButton = () -> {
            boolean anySelected = allItems.stream().anyMatch(row -> row.selectedProperty().get());
            checkoutButton.setDisable(!anySelected);
        };

        for (ItemRow row : allItems) {
            row.selectedProperty().addListener((obs, oldVal, newVal) -> syncCheckoutButton.run());
        }

        HBox filterBar = new HBox(8, new Label("Filter:"), filterBox);
        HBox bottomBar = new HBox(checkoutButton);
        bottomBar.setAlignment(Pos.CENTER_RIGHT);

        VBox viewItemsContent = new VBox(8, filterBar, allItemsTable, bottomBar);
        viewItemsContent.setPadding(new Insets(10));

        // --- Tabs & Top Bar ---
        Tab myItemsTab = new Tab("My Items", myItemsContent);
        myItemsTab.setClosable(false);

        Tab viewItemsTab = new Tab("View Items", viewItemsContent);
        viewItemsTab.setClosable(false);

        TabPane tabPane = new TabPane(myItemsTab, viewItemsTab);
        HBox.setHgrow(tabPane, Priority.ALWAYS);

        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (oldTab != newTab) {
                searchField.clear();
            }
        });

        HBox topBar = new HBox(8, tabPane, searchField);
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
