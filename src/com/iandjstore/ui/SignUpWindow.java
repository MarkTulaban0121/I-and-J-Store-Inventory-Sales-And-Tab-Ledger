package com.iandjstore.ui;

import com.iandjstore.db.UserDAO;
import com.iandjstore.model.User;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class SignUpWindow {

    public void start(Stage signUpStage) {
        signUpStage.setTitle("I & J Store - Sign Up");

        VBox root = new VBox(14);
        root.setPadding(new Insets(35));
        root.setAlignment(Pos.TOP_CENTER);
        root.setBackground(new Background(
                new BackgroundFill(Color.web("#C28A1A"), CornerRadii.EMPTY, Insets.EMPTY)
        ));

        Label titleLabel = new Label("Create Account");
        titleLabel.setFont(new Font("Arial Bold", 36));
        titleLabel.setTextFill(Color.WHITE);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);

        Label usernameLabel = new Label("Username:");
        usernameLabel.setTextFill(Color.WHITE);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setPrefWidth(250);

        Label emailLabel = new Label("Email Address:");
        emailLabel.setTextFill(Color.WHITE);

        TextField emailField = new TextField();
        emailField.setPromptText("Enter e-mail");
        emailField.setPrefWidth(250);

        Label passwordLabel = new Label("Password:");
        passwordLabel.setTextFill(Color.WHITE);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setPrefWidth(250);

        Label confirmLabel = new Label("Confirm Password:");
        confirmLabel.setTextFill(Color.WHITE);

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm password");
        confirmField.setPrefWidth(250);

        Button createButton = new Button("Create Account");
        createButton.setPrefWidth(180);
        createButton.setPrefHeight(38);
        createButton.setStyle(
                "-fx-background-color: #1E90FF;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 14px;"
        );

        Button backButton = new Button("Back to Login");
        backButton.setPrefWidth(180);
        backButton.setPrefHeight(38);
        backButton.setStyle(
                "-fx-background-color: darkblue;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 14px;"
        );

        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);

        grid.add(emailLabel, 0, 1);
        grid.add(emailField, 1, 1);

        grid.add(passwordLabel, 0, 2);
        grid.add(passwordField, 1, 2);

        grid.add(confirmLabel, 0, 3);
        grid.add(confirmField, 1, 3);

        VBox buttonsBox = new VBox(10);
        buttonsBox.setAlignment(Pos.CENTER);
        buttonsBox.getChildren().addAll(createButton, backButton);

        root.getChildren().addAll(titleLabel, grid, buttonsBox);

        Scene scene = new Scene(root, 600, 500);

        signUpStage.setScene(scene);
        signUpStage.setResizable(false);
        signUpStage.show();

        createButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText().trim();
            String confirmPassword = confirmField.getText().trim();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please fill in all fields.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                showAlert(Alert.AlertType.ERROR, "Password Error", "Passwords do not match.");
                return;
            }

            User user = new User(username, email, password);

            UserDAO userDAO = new UserDAO();
            boolean success = userDAO.insertUser(user);

            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Account Created", "Account created successfully.");

                LoginWindow loginWindow = new LoginWindow();
                Stage loginStage = new Stage();
                loginWindow.start(loginStage);

                signUpStage.close();
            } else {
                showAlert(Alert.AlertType.ERROR, "Sign Up Failed", "Username or email already exists.");
            }
        });

        backButton.setOnAction(e -> {
            LoginWindow loginWindow = new LoginWindow();
            Stage loginStage = new Stage();
            loginWindow.start(loginStage);

            signUpStage.close();
        });
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}