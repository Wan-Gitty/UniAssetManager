package com.uniasset.View;

import com.uniasset.Manager.MaintenanceManager;
import com.uniasset.Model.Borrowing;
import com.uniasset.Model.MaintenanceRequest;
import com.uniasset.Model.MaintenanceStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ReturnMaintenanceView extends BorderPane {
    private final MaintenanceManager maintenanceManager;
    private final ObservableList<MaintenanceRequest> rows;
    private final TableView<MaintenanceRequest> table;
    private final ComboBox<Borrowing> activeBorrowingsBox;

    public ReturnMaintenanceView(MaintenanceManager maintenanceManager) {
        this.maintenanceManager = maintenanceManager;
        this.rows = FXCollections.observableArrayList(maintenanceManager.getAllRequests());
        this.table = new TableView<>();
        this.activeBorrowingsBox = new ComboBox<>();

        setPadding(new Insets(16));
        setLeft(buildLeftForm());
        setCenter(buildTableSection());
        refreshBorrowings();
    }

    private VBox buildLeftForm() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(0, 16, 0, 0));
        box.setPrefWidth(340);

        Label heading = new Label("Return & Maintenance");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        activeBorrowingsBox.setPromptText("Select active borrowing (optional)");
        activeBorrowingsBox.setMaxWidth(Double.MAX_VALUE);

        TextField borrowingIdField = new TextField();
        borrowingIdField.setPromptText("Borrowing ID (e.g., BRW-001)");

        TextField assetIdField = new TextField();
        assetIdField.setPromptText("Asset ID (auto-filled if borrowing selected)");

        TextField userIdField = new TextField();
        userIdField.setPromptText("User / Student ID");

        activeBorrowingsBox.setOnAction(e -> {
            Borrowing selected = activeBorrowingsBox.getValue();
            if (selected != null) {
                borrowingIdField.setText(selected.getBorrowingId());
                assetIdField.setText(selected.getAssetId());
                userIdField.setText(selected.getStudentId());
            }
        });

        CheckBox damagedBox = new CheckBox("Damaged / Requires Maintenance");

        TextArea issueArea = new TextArea();
        issueArea.setPromptText("Issue description...");
        issueArea.setPrefRowCount(3);
        issueArea.setWrapText(true);

        Button returnBtn = new Button("Process Return");
        returnBtn.setMaxWidth(Double.MAX_VALUE);
        returnBtn.setOnAction(e -> {
            try {
                MaintenanceRequest ticket = maintenanceManager.processReturn(
                        borrowingIdField.getText(),
                        assetIdField.getText(),
                        userIdField.getText(),
                        damagedBox.isSelected(),
                        issueArea.getText()
                );
                refresh();
                borrowingIdField.clear();
                assetIdField.clear();
                userIdField.clear();
                damagedBox.setSelected(false);
                issueArea.clear();

                if (ticket != null) {
                    showAlert(Alert.AlertType.INFORMATION, "Returned with Ticket",
                            "Borrowing returned. Created maintenance ticket: " + ticket.getRequestId());
                } else {
                    showAlert(Alert.AlertType.INFORMATION, "Returned",
                            "Borrowing returned and asset marked AVAILABLE.");
                }
            } catch (RuntimeException ex) {
                showAlert(Alert.AlertType.WARNING, "Return Error", ex.getMessage());
            }
        });

        Button ticketBtn = new Button("Log Standalone Ticket");
        ticketBtn.setMaxWidth(Double.MAX_VALUE);
        ticketBtn.setOnAction(e -> {
            try {
                MaintenanceRequest ticket = maintenanceManager.createMaintenanceTicket(
                        borrowingIdField.getText(),
                        assetIdField.getText(),
                        userIdField.getText(),
                        issueArea.getText()
                );
                refresh();
                issueArea.clear();
                showAlert(Alert.AlertType.INFORMATION, "Ticket Created",
                        "Created maintenance ticket: " + ticket.getRequestId());
            } catch (RuntimeException ex) {
                showAlert(Alert.AlertType.WARNING, "Ticket Error", ex.getMessage());
            }
        });

        box.getChildren().addAll(
                heading,
                new Label("Active Borrowings"), activeBorrowingsBox,
                new Label("Borrowing ID"), borrowingIdField,
                new Label("Asset ID"), assetIdField,
                new Label("User / Student ID"), userIdField,
                damagedBox,
                new Label("Issue Description"), issueArea,
                returnBtn,
                ticketBtn
        );
        return box;
    }

    private VBox buildTableSection() {
        VBox box = new VBox(10);

        Label heading = new Label("Maintenance Tickets");
        heading.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableColumn<MaintenanceRequest, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("requestId"));

        TableColumn<MaintenanceRequest, String> brwCol = new TableColumn<>("Borrowing");
        brwCol.setCellValueFactory(new PropertyValueFactory<>("borrowingId"));

        TableColumn<MaintenanceRequest, String> assetCol = new TableColumn<>("Asset");
        assetCol.setCellValueFactory(new PropertyValueFactory<>("assetId"));

        TableColumn<MaintenanceRequest, String> issueCol = new TableColumn<>("Issue");
        issueCol.setCellValueFactory(new PropertyValueFactory<>("issueDescription"));
        issueCol.setPrefWidth(210);

        TableColumn<MaintenanceRequest, MaintenanceStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<MaintenanceRequest, String> notesCol = new TableColumn<>("Resolution Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("resolutionNotes"));
        notesCol.setPrefWidth(180);

        table.getColumns().addAll(idCol, brwCol, assetCol, issueCol, statusCol, notesCol);
        table.setItems(rows);

        ComboBox<MaintenanceStatus> statusBox = new ComboBox<>(
                FXCollections.observableArrayList(MaintenanceStatus.values())
        );
        statusBox.setValue(MaintenanceStatus.IN_PROGRESS);

        TextField notesField = new TextField();
        notesField.setPromptText("Resolution notes...");
        notesField.setPrefWidth(220);

        Button updateBtn = new Button("Update Status");
        updateBtn.setOnAction(e -> {
            MaintenanceRequest selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a maintenance ticket first.");
                return;
            }
            maintenanceManager.updateTicketStatus(
                    selected.getRequestId(),
                    statusBox.getValue(),
                    notesField.getText()
            );
            refresh();
            notesField.clear();
        });

        HBox controls = new HBox(8, statusBox, notesField, updateBtn);
        box.getChildren().addAll(heading, table, controls);
        return box;
    }

    public void refreshBorrowings() {
        activeBorrowingsBox.setItems(FXCollections.observableArrayList(maintenanceManager.getActiveBorrowings()));
    }

    public void refresh() {
        rows.setAll(maintenanceManager.getAllRequests());
        refreshBorrowings();
        table.refresh();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
