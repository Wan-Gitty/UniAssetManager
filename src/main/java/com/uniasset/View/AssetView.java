package com.uniasset.View;

import com.uniasset.MainApp;
import com.uniasset.Manager.AssetManager;
import com.uniasset.Model.Asset;
import com.uniasset.Model.AssetStatus;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;



import java.time.LocalDate;
import java.util.Optional;

/** Pure JavaFX view for browsing and (staff only) managing assets. */
public class AssetView {

    private final AssetManager manager;
    private final ObservableList<Asset> data = FXCollections.observableArrayList();
    private TableView<Asset> table;
    private TextField searchField;

    public AssetView() {
        this(new AssetManager());
    }

    public AssetView(AssetManager manager) {
        this.manager = manager;
    }

    public VBox createView() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        Label title = new Label("Asset Management");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        searchField = new TextField();
        searchField.setPromptText("Search by ID, name or category...");
        searchField.textProperty().addListener((obs, o, n) ->
                data.setAll(manager.searchAssets(n)));

        table = buildTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        refresh();

        root.getChildren().addAll(title, searchField, table);

        // Role-based controls
        String role = (MainApp.currentUser != null) ? MainApp.currentUser.getRole() : "";
        if ("STAFF".equalsIgnoreCase(role)) {
            root.getChildren().add(buildStaffButtons());
        }
        return root;
    }

    // ---------------- Table ----------------

    private TableView<Asset> buildTable() {
        TableView<Asset> tv = new TableView<>(data);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.getColumns().add(column("ID",        a -> a.getAssetId()));
        tv.getColumns().add(column("Name",      a -> a.getName()));
        tv.getColumns().add(column("Category",  a -> a.getCategory()));
        tv.getColumns().add(column("Status",    a -> a.getStatus().toString()));
        tv.getColumns().add(column("Condition", a -> a.getCondition()));
        tv.getColumns().add(column("Details",   a -> a.getAssetDetails()));
        return tv;
    }

    private TableColumn<Asset, String> column(String header,
                                              java.util.function.Function<Asset, String> getter) {
        TableColumn<Asset, String> col = new TableColumn<>(header);
        col.setCellValueFactory(cd -> new SimpleStringProperty(getter.apply(cd.getValue())));
        return col;
    }

    private void refresh() {
        data.setAll(manager.searchAssets(searchField == null ? "" : searchField.getText()));
    }

    // ---------------- Staff controls ----------------

    private HBox buildStaffButtons() {
        Button addIT   = new Button("Add IT Equipment");
        Button addLab  = new Button("Add Lab Equipment");
        Button edit    = new Button("Edit");
        Button delete  = new Button("Delete");

        addIT.setOnAction(e -> showAddIT());
        addLab.setOnAction(e -> showAddLab());
        edit.setOnAction(e -> showEdit());
        delete.setOnAction(e -> showDelete());

        HBox box = new HBox(10, addIT, addLab, edit, delete);
        box.setPadding(new Insets(5, 0, 0, 0));
        return box;
    }

    private void showAddIT() {
        TextField name = new TextField(), cond = new TextField("Good"),
                brand = new TextField(), serial = new TextField();
        GridPane form = form("Name", name, "Condition", cond, "Brand", brand, "Serial No.", serial);

        if (confirm("Add IT Equipment", form)) {
            if (name.getText().isBlank()) { warn("Name is required."); return; }
            manager.addAsset(new ITEquipment(manager.generateNextId(), name.getText().trim(),
                    AssetStatus.AVAILABLE, cond.getText().trim(),
                    brand.getText().trim(), serial.getText().trim()));
            refresh();
        }
    }

    private void showAddLab() {
        TextField name = new TextField(), cond = new TextField("Good"), loc = new TextField();
        DatePicker date = new DatePicker(LocalDate.now());
        GridPane form = form("Name", name, "Condition", cond, "Lab Location", loc, "Calibrated On", date);

        if (confirm("Add Lab Equipment", form)) {
            if (name.getText().isBlank() || date.getValue() == null) {
                warn("Name and calibration date are required.");
                return;
            }
            manager.addAsset(new LaboratoryEquipment(manager.generateNextId(), name.getText().trim(),
                    AssetStatus.AVAILABLE, cond.getText().trim(),
                    loc.getText().trim(), date.getValue()));
            refresh();
        }
    }

    private void showEdit() {
        Asset sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Select an asset first."); return; }

        TextField name = new TextField(sel.getName());
        TextField cond = new TextField(sel.getCondition());
        ComboBox<AssetStatus> status = new ComboBox<>(FXCollections.observableArrayList(AssetStatus.values()));
        status.setValue(sel.getStatus());
        GridPane form = form("Name", name, "Condition", cond, "Status", status);

        if (confirm("Edit " + sel.getAssetId(), form)) {
            sel.setName(name.getText().trim());
            sel.setCondition(cond.getText().trim());
            sel.setStatus(status.getValue());
            manager.updateAsset(sel);
            refresh();
        }
    }

    private void showDelete() {
        Asset sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) { warn("Select an asset first."); return; }

        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + sel.getAssetId() + " - " + sel.getName() + "?",
                ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> r = a.showAndWait();
        if (r.isPresent() && r.get() == ButtonType.YES) {
            manager.deleteAsset(sel.getAssetId());
            refresh();
        }
    }

    // ---------------- Helpers ----------------

    /** Builds a label/control grid from alternating (String label, Node control) args. */
    private GridPane form(Object... items) {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(10));
        for (int i = 0, row = 0; i < items.length; i += 2, row++) {
            g.add(new Label((String) items[i]), 0, row);
            g.add((javafx.scene.Node) items[i + 1], 1, row);
        }
        return g;
    }

    private boolean confirm(String title, GridPane form) {
        Dialog<ButtonType> d = new Dialog<>();
        d.setTitle(title);
        d.getDialogPane().setContent(form);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> r = d.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }

    private void warn(String msg) {
        new Alert(Alert.AlertType.WARNING, msg).showAndWait();
    }
}
