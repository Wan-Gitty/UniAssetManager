package com.uniasset.View;

import com.uniasset.Manager.UserManager;
import com.uniasset.Model.Users;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class LoginView {

public VBox createView() {
        VBox root = new VBox(12);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setMaxWidth(380);

        Label titleLabel = new Label("UniAsset com.uniasset.Manager — Login");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        TextField emailField = new TextField();
        emailField.setPromptText("University Email (e.g., aina@uni.edu)");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Label statusLabel = new Label();

        Button loginButton = new Button("Login");
        loginButton.setDefaultButton(true);

        Button registerButton = new Button("Register New Account");

        HBox buttonBox = new HBox(10, loginButton, registerButton);
        buttonBox.setAlignment(Pos.CENTER);

        loginButton.setOnAction(e -> {
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            if (email.isEmpty() || password.isEmpty()) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Please enter both email and password.");
                return;
            }

            Users user = UserManager.authenticate(email, password);
            if (user != null) {
                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Welcome, " + user.getName() + "!");
                MainApp.currentUser = user;
                MainApp.showDashboard();
            } else {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Invalid email or password.");
            }
        });

        registerButton.setOnAction(e -> showRegisterDialog(statusLabel));

        root.getChildren().addAll(titleLabel, emailField, passwordField, buttonBox, statusLabel);
        return root;
    }

    private void showRegisterDialog(Label statusLabel) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Register Account");
        dialog.setHeaderText("Create a New Student or Staff Account");

        ButtonType registerBtnType = new ButtonType("Register", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerBtnType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("STUDENT", "STAFF");
        roleBox.setValue("STUDENT");

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        TextField numberField = new TextField();
        numberField.setPromptText("Student / Staff Number");

        TextField extraField = new TextField();
        extraField.setPromptText("Faculty / Department");

        Label numberLabel = new Label("Student Number:");
        Label extraLabel = new Label("Faculty:");

        roleBox.setOnAction(ev -> {
            if ("STUDENT".equals(roleBox.getValue())) {
                numberLabel.setText("Student Number:");
                extraLabel.setText("Faculty:");
            } else {
                numberLabel.setText("Staff Number:");
                extraLabel.setText("Department:");
            }
        });

        grid.add(new Label("Role:"), 0, 0);
        grid.add(roleBox, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);
        grid.add(new Label("Password:"), 0, 3);
        grid.add(passwordField, 1, 3);
        grid.add(numberLabel, 0, 4);
        grid.add(numberField, 1, 4);
        grid.add(extraLabel, 0, 5);
        grid.add(extraField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(response -> {
            if (response == registerBtnType) {
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String pw = passwordField.getText();
                String num = numberField.getText().trim();
                String extra = extraField.getText().trim();

                if (name.isEmpty() || email.isEmpty() || pw.isEmpty() || num.isEmpty() || extra.isEmpty()) {
                    statusLabel.setStyle("-fx-text-fill: red;");
                    statusLabel.setText("Registration failed: all fields are required.");
                    return;
                }

                Users created;
                if ("STUDENT".equals(roleBox.getValue())) {
                    created = UserManager.registerStudent(name, email, pw, num, extra);
                } else {
                    created = UserManager.registerStaff(name, email, pw, num, extra);
                }

                if (created != null) {
                    statusLabel.setStyle("-fx-text-fill: green;");
                    statusLabel.setText("Registered " + created.getUserId() + " (" + created.getName() + "). Please log in.");
                } else {
                    statusLabel.setStyle("-fx-text-fill: red;");
                    statusLabel.setText("Registration failed: email already registered.");
                }
            }
        });
    }
}
