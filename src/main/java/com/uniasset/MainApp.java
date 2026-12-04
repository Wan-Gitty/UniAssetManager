package com.uniasset;

import com.uniasset.Manager.*;
import com.uniasset.View.*;
import com.uniasset.Manager.AssetManager;
import com.uniasset.Manager.BorrowingManager;
import com.uniasset.Manager.MaintenanceManager;
import com.uniasset.Manager.UserManager;
import com.uniasset.View.DashboardView;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static UserManager userManager = new UserManager();
    public static AssetManager assetManager = new AssetManager();
    public static BorrowingManager borrowingManager = new BorrowingManager(assetManager);
    public static MaintenanceManager maintenanceManager = new MaintenanceManager(assetManager, borrowingManager);
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("UniAsset com.uniasset.Manager");

        loadAllData();
        showLoginScreen();
        primaryStage.show();
    }

    public static void loadAllData() {
        userManager.loadUsers();
        assetManager.getAvailableAssets();
        borrowingManager.loadBorrowings();
        maintenanceManager.loadRequests();
        System.out.println("App started: data loading hook ready.");
    }

    public void showLoginScreen() {
        // TEMPORARY LOGIN SCREEN (Replace with: new LoginView().createView() when Member 1 finishes)
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);

        Label title = new Label("UniAsset com.uniasset.Manager — Temporary Login");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button studentLoginBtn = new Button("Test Login as Student");
        studentLoginBtn.setOnAction(e -> showDashboard("Aina (Student)", "STUDENT"));

        Button staffLoginBtn = new Button("Test Login as Staff");
        staffLoginBtn.setOnAction(e -> showDashboard("Encik Hafiz (Staff)", "STAFF"));

        box.getChildren().addAll(title, studentLoginBtn, staffLoginBtn);

        Scene loginScene = new Scene(box, 850, 550);
        primaryStage.setScene(loginScene);
    }

    public static void showDashboard(String userName, String role) {
        DashboardView dashboard = new DashboardView();
        Scene dashboardScene = new Scene(dashboard.createView(userName, role), 850, 550);
        primaryStage.setScene(dashboardScene);
    }

    public static void main(String[] args) {
        launch(args); // Starts the JavaFX application
    }
}