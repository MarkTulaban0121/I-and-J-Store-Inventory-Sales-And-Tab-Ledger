package com.iandjstore.ui;

import com.iandjstore.db.UserDAO;
import com.iandjstore.model.User;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class LoginWindow extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("I & J Store - Login");

        ImageView bgImage = new ImageView(new Image(getClass().getResource("/resources/ijbg.png").toExternalForm()));
        bgImage.setFitWidth(540);
        bgImage.setFitHeight(600);
        bgImage.setPreserveRatio(true);

        StackPane leftPane = new StackPane(bgImage);
        leftPane.setPrefWidth(540);

        VBox formBox = new VBox(12);
        formBox.setPadding(new Insets(30));
        formBox.setAlignment(Pos.TOP_CENTER);
        formBox.setPrefWidth(360);
        formBox.setBackground(new Background(
                new BackgroundFill(Color.web("#C28A1A"), CornerRadii.EMPTY, Insets.EMPTY)
        ));

        ImageView logo = new ImageView(new Image(getClass().getResource("/resources/ijlogo.png").toExternalForm()));
        logo.setPreserveRatio(true);

        Label titleLabel = new Label("I & J Store");
        titleLabel.setFont(new Font("Arial Bold", 50));
        titleLabel.setPadding(new Insets(6, 0, 0, 0));
        titleLabel.setStyle(
                "-fx-text-fill: white;" +
                "-fx-effect: dropshadow(gaussian, #FF2D2D, 8, 0.9, 0, 0);" +
                "-fx-font-weight: bold;"
        );

        Label subTitleLabel = new Label("Inventory, Business and Tab Ledger");
        subTitleLabel.setFont(new Font("Arial", 17));
        subTitleLabel.setTextFill(Color.WHITE);
        subTitleLabel.setPadding(new Insets(-8, 0, 18, 0));
        subTitleLabel.setStyle(
                "-fx-effect: dropshadow(gaussian, #FF2D2D, 5, 0.8, 0, 0);"
        );

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(8));

        Label usernameLabel = new Label("Username:");
        usernameLabel.setTextFill(Color.WHITE);
        usernameLabel.setFont(Font.font(null, javafx.scene.text.FontWeight.BOLD, 12));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setPrefWidth(180);

        Label passwordLabel = new Label("Password:");
        passwordLabel.setTextFill(Color.WHITE);
        passwordLabel.setFont(Font.font(null, javafx.scene.text.FontWeight.BOLD, 12));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setPrefWidth(180);

        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(120);
        loginButton.setStyle(
                "-fx-background-color: #1E90FF;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        Label noAccountLabel = new Label("Don't have an account yet?");
        noAccountLabel.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 12));
        noAccountLabel.setTextFill(Color.WHITE);

        Button signUpButton = new Button("Sign Up");
        signUpButton.setPrefWidth(120);
        signUpButton.setStyle(
                "-fx-background-color: darkblue;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;"
        );

        VBox buttonsStack = new VBox(8, loginButton, noAccountLabel, signUpButton);
        buttonsStack.setAlignment(Pos.CENTER_LEFT);

        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(passwordLabel, 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label(""), 0, 2);
        grid.add(buttonsStack, 1, 2);

        GridPane.setHalignment(usernameLabel, HPos.RIGHT);
        GridPane.setHalignment(passwordLabel, HPos.RIGHT);

        formBox.getChildren().addAll(
                logo,
                titleLabel,
                subTitleLabel,
                grid
        );

        HBox root = new HBox(leftPane, formBox);
        Scene scene = new Scene(root, 900, 600);

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please enter username and password.");
                return;
            }

            UserDAO userDAO = new UserDAO();
            User user = userDAO.getUserByUsernameAndPassword(username, password);

            if (user != null) {
                showAlert(Alert.AlertType.INFORMATION, "Login Successful", "Welcome, " + user.getUsername() + "!");

                try {
                    Stage dashboardStage = new Stage();
                    DashboardWindow dashboardWindow = new DashboardWindow();
                    dashboardWindow.start(dashboardStage);

                    primaryStage.close();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }

            } else {
                showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
            }
        });

        signUpButton.setOnAction(e -> {
            SignUpWindow signUpWindow = new SignUpWindow();
            Stage signUpStage = new Stage();
            signUpWindow.start(signUpStage);

            primaryStage.close();
        });
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}