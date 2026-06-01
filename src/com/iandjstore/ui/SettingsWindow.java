package com.iandjstore.ui;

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

public class SettingsWindow extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("I & J Store - Settings");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F7F7F7;");

        VBox sidebar = new VBox(22);
        sidebar.setPadding(new Insets(25, 18, 20, 18));
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-background-color: #8A5A00;");
        sidebar.setAlignment(Pos.TOP_CENTER);

        ImageView logo = new ImageView(new Image(getClass().getResource("/resources/ijlogo.png").toExternalForm()));
        logo.setFitWidth(120);
        logo.setFitHeight(120);
        logo.setPreserveRatio(true);

        Label appTitle = new Label("I & J Store");
        appTitle.setFont(new Font("Arial Bold", 28));
        appTitle.setTextFill(Color.WHITE);

        Button dashboardBtn = createMenuButton("Dashboard");
        Button inventoryBtn = createMenuButton("Inventory");
        Button salesBtn = createMenuButton("Sales Ledger");
        Button tabBtn = createMenuButton("Tab Ledger");
        Button settingsBtn = createActiveMenuButton("Settings");
        Button signOutBtn = createMenuButton("Sign Out");

        dashboardBtn.setOnAction(e -> openDashboard(primaryStage));
        inventoryBtn.setOnAction(e -> openInventory(primaryStage));
        salesBtn.setOnAction(e -> openSales(primaryStage));
        tabBtn.setOnAction(e -> openTab(primaryStage));
        signOutBtn.setOnAction(e -> {
            try {
                Stage loginStage = new Stage();

                LoginWindow loginWindow = new LoginWindow();
                loginWindow.start(loginStage);

                primaryStage.close();

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        sidebar.getChildren().addAll(
                logo, appTitle, dashboardBtn, inventoryBtn,
                salesBtn, tabBtn, settingsBtn, signOutBtn
        );

        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(22, 32, 22, 32));
        mainContent.setStyle("-fx-background-color: #F7F7F7;");

        Label title = new Label("Settings");
        title.setFont(new Font("Arial Bold", 36));
        title.setTextFill(Color.web("#8A5A00"));

        Label subtitle = new Label("Configure inventory alerts, debt rules, and store management preferences.");
        subtitle.setFont(new Font("Arial", 14));
        subtitle.setTextFill(Color.web("#666666"));

        HBox contentBox = new HBox(16);

        VBox leftPanel = new VBox(10);
        leftPanel.setPrefWidth(360);

        VBox inventoryCard = new VBox(10);
        inventoryCard.setPadding(new Insets(14));
        inventoryCard.setPrefWidth(360);
        inventoryCard.setStyle(cardStyle());

        Label inventoryTitle = new Label("Inventory Settings");
        inventoryTitle.setFont(new Font("Arial Bold", 15));
        inventoryTitle.setTextFill(Color.web("#8A5A00"));

        CheckBox lowStockCheck = new CheckBox("Enable Low Stock Alert");
        lowStockCheck.setSelected(true);

        Label alertLabel = new Label("Alert Threshold");
        Spinner<Integer> alertSpinner = new Spinner<>(0, 999, 10);
        alertSpinner.setPrefWidth(240);

        Label criticalLabel = new Label("Critical Level");
        Spinner<Integer> criticalSpinner = new Spinner<>(0, 999, 5);
        criticalSpinner.setPrefWidth(240);

        inventoryCard.getChildren().addAll(
                inventoryTitle,
                lowStockCheck,
                alertLabel,
                alertSpinner,
                criticalLabel,
                criticalSpinner
        );

        VBox debtCard = new VBox(8);
        debtCard.setPadding(new Insets(14));
        debtCard.setPrefWidth(360);
        debtCard.setStyle(cardStyle());

        Label debtTitle = new Label("Debt Settings");
        debtTitle.setFont(new Font("Arial Bold", 15));
        debtTitle.setTextFill(Color.web("#8A5A00"));

        CheckBox lateFeesCheck = new CheckBox("Automatically apply late fees");

        Label creditLimitLabel = new Label("Maximum Credit Limit");
        TextField creditLimitField = new TextField();
        creditLimitField.setPromptText("Enter credit limit");
        creditLimitField.setPrefWidth(240);

        Label dueDaysLabel = new Label("Payment Due Days");
        Spinner<Integer> dueDaysSpinner = new Spinner<>(0, 365, 0);
        dueDaysSpinner.setPrefWidth(240);

        Label lateFeeLabel = new Label("Late Fee Percentage");
        Spinner<Integer> lateFeeSpinner = new Spinner<>(0, 100, 0);
        lateFeeSpinner.setPrefWidth(240);

        debtCard.getChildren().addAll(
                debtTitle,
                lateFeesCheck,
                creditLimitLabel,
                creditLimitField,
                dueDaysLabel,
                dueDaysSpinner,
                lateFeeLabel,
                lateFeeSpinner
        );

        leftPanel.getChildren().addAll(inventoryCard, debtCard);

        VBox rightPanel = new VBox(10);
        rightPanel.setPrefWidth(650);

        VBox storeCard = new VBox(8);
        storeCard.setPadding(new Insets(14));
        storeCard.setPrefWidth(650);
        storeCard.setStyle(cardStyle());

        Label storeTitle = new Label("Store Information");
        storeTitle.setFont(new Font("Arial Bold", 15));
        storeTitle.setTextFill(Color.web("#8A5A00"));

        Label storeNameLabel = new Label("Store Name");
        TextField storeNameField = new TextField("I & J Store");
        storeNameField.setPrefWidth(560);

        Label ownerLabel = new Label("Owner / Manager");
        TextField ownerField = new TextField();
        ownerField.setPromptText("Enter owner or manager name");

        Label contactLabel = new Label("Contact Number");
        TextField contactField = new TextField();
        contactField.setPromptText("Enter contact number");

        storeCard.getChildren().addAll(
                storeTitle,
                storeNameLabel,
                storeNameField,
                ownerLabel,
                ownerField,
                contactLabel,
                contactField
        );

        VBox systemCard = new VBox(8);
        systemCard.setPadding(new Insets(14));
        systemCard.setPrefWidth(650);
        systemCard.setStyle(cardStyle());

        Label systemTitle = new Label("System Options");
        systemTitle.setFont(new Font("Arial Bold", 15));
        systemTitle.setTextFill(Color.web("#8A5A00"));

        CheckBox confirmDeleteCheck = new CheckBox("Ask confirmation before deleting records");
        confirmDeleteCheck.setSelected(true);

        CheckBox autoRefreshCheck = new CheckBox("Auto-refresh tables after saving changes");
        autoRefreshCheck.setSelected(true);

        CheckBox showDashboardCheck = new CheckBox("Show dashboard after login");
        showDashboardCheck.setSelected(true);

        systemCard.getChildren().addAll(
                systemTitle,
                confirmDeleteCheck,
                autoRefreshCheck,
                showDashboardCheck
        );

        VBox buttonCard = new VBox(10);
        buttonCard.setPadding(new Insets(14));
        buttonCard.setPrefWidth(650);
        buttonCard.setStyle(cardStyle());

        Label actionTitle = new Label("Actions");
        actionTitle.setFont(new Font("Arial Bold", 15));
        actionTitle.setTextFill(Color.web("#8A5A00"));

        HBox actionButtons = new HBox(12);
        actionButtons.setAlignment(Pos.CENTER_LEFT);

        Button saveButton = createGreenButton("Save Settings");
        Button resetButton = createGoldWideButton("Reset to Default");
        Button clearButton = createRedButton("Clear Fields");

        actionButtons.getChildren().addAll(saveButton, resetButton, clearButton);

        buttonCard.getChildren().addAll(actionTitle, actionButtons);

        rightPanel.getChildren().addAll(storeCard, systemCard, buttonCard);

        contentBox.getChildren().addAll(leftPanel, rightPanel);

        mainContent.getChildren().addAll(title, subtitle, contentBox);

        root.setLeft(sidebar);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1100, 650);

        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }


    private void openDashboard(Stage stage) {
        try {
            new DashboardWindow().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openInventory(Stage stage) {
        try {
            new InventoryWindow().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openSales(Stage stage) {
        try {
            new SalesLedgerWindow().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openTab(Stage stage) {
        try {
            new TabLedgerWindow().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void openSettings(Stage stage) {
        try {
            new SettingsWindow().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private String cardStyle() {
        return "-fx-background-color: white;" +
                "-fx-border-color: #D6D6D6;" +
                "-fx-border-width: 1;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;";
    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(200);
        button.setPrefHeight(48);
        button.setAlignment(Pos.CENTER);
        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0;"
        );
        return button;
    }

    private Button createActiveMenuButton(String text) {
        Button button = createMenuButton(text);
        button.setStyle(
                "-fx-background-color: #C28A1A;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0;" +
                "-fx-background-radius: 8;"
        );
        return button;
    }

    private Button createGreenButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(150);
        button.setStyle("-fx-background-color: #2E8B57; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createGoldWideButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(150);
        button.setStyle("-fx-background-color: #C28A1A; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createRedButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(150);
        button.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    public static void main(String[] args) {
        launch(args);
    }
}