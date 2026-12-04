package com.uniasset.View;

import com.uniasset.Manager.BorrowingManager;
import com.uniasset.Manager.AssetManager;
import com.uniasset.Model.Asset;
import com.uniasset.Model.Borrowing;

import java.time.LocalDate;
import java.util.Comparator;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** JavaFX view for Member 3. Pass role STUDENT or STAFF and the logged-in student ID. */
public class BorrowingView {
    private final BorrowingManager borrowingManager;
    private final AssetManager assetManager;
    private final String role;
    private final String studentId;
    private final TableView<Borrowing> table = new TableView<>();
    private final Label message = new Label();

    public BorrowingView(BorrowingManager borrowingManager, AssetManager assetManager,
                         String role, String studentId) {
        this.borrowingManager = borrowingManager;
        this.assetManager = assetManager;
        this.role = role == null ? "" : role.toUpperCase();
        this.studentId = studentId;
    }

    public VBox createView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(18));
        root.getChildren().addAll(new Label("Borrowing Management"), buildTable());
        if ("STUDENT".equals(role)) {
            root.getChildren().addAll(studentControls(), message);
            refreshStudent();
        } else if ("STAFF".equals(role)) {
            root.getChildren().addAll(staffControls(), message);
            refreshStaff("Pending Requests");
        } else {
            message.setText("Access denied. Student or Staff role required.");
            root.getChildren().add(message);
        }
        return root;
    }
    private TableView<Borrowing> buildTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        TableColumn<Borrowing,String> id = new TableColumn<>("Borrowing ID");
        id.setCellValueFactory(new PropertyValueFactory<>("borrowingId"));
        TableColumn<Borrowing,String> student = new TableColumn<>("Student ID");
        student.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        TableColumn<Borrowing,String> asset = new TableColumn<>("Asset ID");
        asset.setCellValueFactory(new PropertyValueFactory<>("assetId"));
        TableColumn<Borrowing,LocalDate> due = new TableColumn<>("Due Date");
        due.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        TableColumn<Borrowing,String> status = new TableColumn<>("Status");
        status.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus().name()));
        TableColumn<Borrowing,String> overdue = new TableColumn<>("Overdue");
        overdue.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().isOverdue() ? "YES" : "NO"));
        table.getColumns().addAll(id, student, asset, due, status, overdue);
        table.setPlaceholder(new Label("No borrowing records."));
        return table;
    }
    private HBox studentControls() {
        ComboBox<Asset> assets = new ComboBox<>(FXCollections.observableArrayList(assetManager.getAvailableAssets()));
        assets.setPromptText("Select available asset");
        assets.setCellFactory(v -> new ListCell<>() {
            protected void updateItem(Asset a, boolean empty) { super.updateItem(a, empty); setText(empty || a == null ? null : a.getName()+" ("+a.getAssetId()+")"); }
        });
        assets.setButtonCell(new ListCell<>() {
            protected void updateItem(Asset a, boolean empty) { super.updateItem(a, empty); setText(empty || a == null ? null : a.getName()+" ("+a.getAssetId()+")"); }
        });
        DatePicker due = new DatePicker();
        Button submit = new Button("Submit Request");
        submit.setOnAction(e -> {
            try {
                if (assets.getValue() == null || due.getValue() == null) throw new IllegalArgumentException("Select an asset and due date.");
                Borrowing b = borrowingManager.createRequest(studentId, assets.getValue().getAssetId(), due.getValue());
                message.setText("Request " + b.getBorrowingId() + " submitted.");
                assets.getItems().setAll(assetManager.getAvailableAssets());
                due.setValue(null);
                refreshStudent();
            } catch (RuntimeException ex) { message.setText(ex.getMessage()); }
        });
        return new HBox(10, new Label("Asset"), assets, new Label("Due date"), due, submit);
    }
    private HBox staffControls() {
        ComboBox<String> filter = new ComboBox<>(FXCollections.observableArrayList("All Requests","Pending Requests","Overdue Borrowings"));
        filter.setValue("Pending Requests");
        filter.setOnAction(e -> refreshStaff(filter.getValue()));
        Button approve = new Button("Approve Selected");
        approve.setOnAction(e -> {
            Borrowing b = table.getSelectionModel().getSelectedItem();
            if (b == null) message.setText("Select a request first.");
            else if (borrowingManager.approveRequest(b.getBorrowingId())) { message.setText("Request approved."); refreshStaff(filter.getValue()); }
            else message.setText("Approval failed. Check request and asset status.");
        });
        Button reject = new Button("Reject Selected");
        reject.setOnAction(e -> {
            Borrowing b = table.getSelectionModel().getSelectedItem();
            if (b == null) message.setText("Select a request first.");
            else if (borrowingManager.rejectRequest(b.getBorrowingId())) { message.setText("Request rejected."); refreshStaff(filter.getValue()); }
            else message.setText("Only pending requests can be rejected.");
        });
        return new HBox(10, filter, approve, reject);
    }
    private void refreshStudent() {
        table.setItems(FXCollections.observableArrayList(borrowingManager.getBorrowingsByStudent(studentId)));
        table.getItems().sort(Comparator.comparing(Borrowing::getRequestDate).reversed());
    }
    private void refreshStaff(String filter) {
        var records = switch (filter) {
            case "Pending Requests" -> borrowingManager.getPendingRequests();
            case "Overdue Borrowings" -> borrowingManager.getOverdueBorrowings();
            default -> borrowingManager.getAllBorrowings();
        };
        table.setItems(FXCollections.observableArrayList(records));
        table.getItems().sort(Comparator.comparing(Borrowing::getRequestDate).reversed());
    }
}
