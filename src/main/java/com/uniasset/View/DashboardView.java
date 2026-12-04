package com.uniasset.View;

import com.uniasset.MainApp;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class DashboardView {

    private BorderPane rootLayout;

    public BorderPane createView(String userName, String role){
        rootLayout = new BorderPane();

        rootLayout.setTop(buildTopBar(userName, role));
        rootLayout.setLeft(buildSidebar(role));

        Label welcome = new Label("Welcome to Dashboard com.uniasset.View, "+ userName+"! Select an option from the left menu");
        welcome.setStyle("-fx-font-size: 16");
        setCenterContent(welcome);


        return rootLayout;
    }


    private HBox buildTopBar(String userName, String role){

        HBox topBar = new HBox(15);
        topBar.setPadding(new Insets(12,20,12,20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: #1E3A5F");

        Label appTitle = new Label("UniAssetManager");
        appTitle.setStyle("-fx-text-fill: white; -fx-font-size: 18; -fx-font-weight: bold;");

        Region spcer = new Region();
        HBox.setHgrow(spcer, Priority.ALWAYS);

        Label userInfo = new Label(userName+" (" + role + ")");
        userInfo.setStyle("-fx-text-fill: #DCE6F1; -fx-fint-size: 13");

        Button logoutBtn = new Button("Logout");
        logoutBtn.setOnAction(event -> MainApp.showLoginScreen());

        topBar.getChildren().addAll(appTitle, spcer, userInfo, logoutBtn);
        return topBar;

    }

    private VBox buildSidebar (String role){
        VBox sidebar = new VBox(10);
        sidebar.setPadding( new Insets(10));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: #1E3A5F; -fx-border-color: #CBD5E1; -fx-border-width: 0 1 0 0 ");

        Button assetBtn = createMenuButton("Asset");
        assetBtn.setOnAction(event -> {
            setCenterContent(new BorrowingView().createView());
        });

        Button borrowBtn = createMenuButton("Borrow");
        borrowBtn.setOnAction(event -> {
            setCenterContent(new BorrowingView().createView());
        });

        sidebar.getChildren().addAll(assetBtn, borrowBtn);

        if ("STAFF".equalsIgnoreCase(role)){
            Button returnMainbtn = createMenuButton("Returns & Maintenance");
            returnMainbtn.setOnAction(event -> {
                setCenterContent(new ReturnMaintenanceView().createView());
            });

            Button reportBtn = createMenuButton("Systme Report");
            reportBtn.setOnAction(event -> {
                setCenterContent(new ReportView().createView());
            });

            sidebar.getChildren().addAll(returnMainbtn, reportBtn);
        }

        return sidebar;

    }

    private Button createMenuButton(String text){
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle("-fx-padding: 10 12; -fx-font-size: 13");

        return btn;
    }


    public void setCenterContent (Node node){
        rootLayout.setCenter(node);

    }


}
