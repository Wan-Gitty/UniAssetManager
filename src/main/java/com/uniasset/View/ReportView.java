package com.uniasset.View;

import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;


public class ReportView {

    public VBox createView(){

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));

        Label title = new Label("System Summary Report");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextArea reportArea = new TextArea();
        reportArea.setEditable(false);
        reportArea.setPrefHeight(280);
        reportArea.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px");
        reportArea.setText(buildSummaryReportText());

        Label statusLabel = new Label();
        Button exportBtn = new Button("Export Report tp File");
        exportBtn.setStyle("-fx-background-color: #1E3A5F; -fx-text-fill: white; -fx-padding: 8 16");

        exportBtn.setOnAction(e -> {
            exportReportToFile(reportArea.getText());
            statusLabel.setText("Exported successfully");
        });

        layout.getChildren().addAll(title, reportArea, exportBtn, statusLabel);
        return layout;

    }

    public String buildSummaryReportText() {

        int totalUsers = 10;
        int totalAssets = 10;
        int availableAssets = 10;
        int borrowedAssets = 10;
        int openMaintenance = 0;

        /* UNCOMMENT IN PHASE 3 WHEN TEAMMATES MERGE:
        totalUsers = com.uniasset.MainApp.userManager.getAllUsers().size();
        totalAssets = com.uniasset.MainApp.assetManager.getAllAssets().size();
        availableAssets = com.uniasset.MainApp.assetManager.getAvailableAssets().size();
        borrowedAssets = com.uniasset.MainApp.borrowingManager.getActiveBorrowings().size();
        openMaintenance = com.uniasset.MainApp.maintenanceManager.getOpenRequests().size();
        */

        return "=== UNIASSET MANAGER LIVE REPORT ===\n"
                + "Total Registered Users : " + totalUsers + "\n"
                + "Total Equipment Assets : " + totalAssets + "\n"
                + "  - Available          : " + availableAssets + "\n"
                + "  - Currently Borrowed : " + borrowedAssets + "\n"
                + "Open Maintenance       : " + openMaintenance + "\n";

    }


    private void exportReportToFile(String content){

        System.out.println("Exporting Report to file..."+content);

        /*ArrayList<String> lines = new ArrayList<>();
        lines.add(content);
        FileManager.writeLines("data/system_report.txt", lines);
         */

    }

}
