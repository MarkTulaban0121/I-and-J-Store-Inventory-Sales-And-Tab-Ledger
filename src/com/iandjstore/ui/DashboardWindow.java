package com.iandjstore.ui;

import com.iandjstore.db.Database;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.*;
import java.time.LocalDate;

public class DashboardWindow extends Application {

    private Label totalItemsValue;
    private Label todaySalesValue;
    private Label activeDebtsValue;
    private Label lowStockValue;

    private TableView<ActivityRecord> activityTable;
    private ObservableList<ActivityRecord> activityList;

    private ProgressBar inventoryProgress;
    private ProgressBar salesProgress;
    private ProgressBar debtProgress;

    private VBox alertsList;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("I & J Store - Dashboard");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F7F7F7;");

        root.setLeft(createSidebar(primaryStage));
        root.setCenter(createDashboardContent());

        Scene scene = new Scene(root, 1100, 650);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        refreshDashboard();

        Timeline autoRefresh = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> refreshDashboard())
        );
        autoRefresh.setCycleCount(Timeline.INDEFINITE);
        autoRefresh.play();

        primaryStage.setOnCloseRequest(e -> autoRefresh.stop());
    }

    private VBox createSidebar(Stage stage) {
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

        Button dashboardBtn = createActiveMenuButton("Dashboard");
        Button inventoryBtn = createMenuButton("Inventory");
        Button salesBtn = createMenuButton("Sales Ledger");
        Button tabBtn = createMenuButton("Tab Ledger");
        Button settingsBtn = createMenuButton("Settings");
        Button signOutBtn = createMenuButton("Sign Out");

        inventoryBtn.setOnAction(e -> new InventoryWindow().start(stage));
        salesBtn.setOnAction(e -> new SalesLedgerWindow().start(stage));
        tabBtn.setOnAction(e -> new TabLedgerWindow().start(stage));
        settingsBtn.setOnAction(e -> new SettingsWindow().start(stage));

        signOutBtn.setOnAction(e -> {
            stage.close();
            new LoginWindow().start(new Stage());
        });

        sidebar.getChildren().addAll(
                logo, appTitle, dashboardBtn, inventoryBtn,
                salesBtn, tabBtn, settingsBtn, signOutBtn
        );

        return sidebar;
    }

    private VBox createDashboardContent() {
        VBox mainContent = new VBox(12);
        mainContent.setPadding(new Insets(22, 32, 22, 32));
        mainContent.setStyle("-fx-background-color: #F7F7F7;");

        Label title = new Label("Dashboard");
        title.setFont(new Font("Arial Bold", 36));
        title.setTextFill(Color.web("#8A5A00"));

        Label subtitle = new Label("Overview of inventory, sales, business contacts, and customer tabs.");
        subtitle.setFont(new Font("Arial", 14));
        subtitle.setTextFill(Color.web("#666666"));

        totalItemsValue = new Label("0");
        todaySalesValue = new Label("₱ 0.00");
        activeDebtsValue = new Label("₱ 0.00");
        lowStockValue = new Label("0");

        HBox cardsBox = new HBox(18);
        cardsBox.getChildren().addAll(
                createDashboardCard("Total Items", totalItemsValue, "📦"),
                createDashboardCard("Today’s Sales", todaySalesValue, "₱"),
                createDashboardCard("Active Debts", activeDebtsValue, "$"),
                createDashboardCard("Low Stock Items", lowStockValue, "⚠")
        );

        HBox lowerSection = new HBox(16);

        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(14));
        tableCard.setPrefWidth(700);
        tableCard.setStyle(cardStyle());

        Label tableTitle = new Label("Recent Business Activity");
        tableTitle.setFont(new Font("Arial Bold", 15));
        tableTitle.setTextFill(Color.web("#8A5A00"));

        activityTable = new TableView<>();
        activityTable.setPrefSize(670, 275);
        activityTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ActivityRecord, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<ActivityRecord, String> typeColumn = new TableColumn<>("Activity Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<ActivityRecord, String> nameColumn = new TableColumn<>("Item / Customer");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<ActivityRecord, String> amountColumn = new TableColumn<>("Amount");
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<ActivityRecord, String> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        activityTable.getColumns().addAll(dateColumn, typeColumn, nameColumn, amountColumn, statusColumn);

        tableCard.getChildren().addAll(tableTitle, activityTable);

        VBox sidePanel = new VBox(10);
        sidePanel.setPrefWidth(300);

        VBox summaryCard = new VBox(6);
        summaryCard.setPadding(new Insets(14));
        summaryCard.setPrefWidth(300);
        summaryCard.setStyle(cardStyle());

        Label summaryTitle = new Label("Quick Summary");
        summaryTitle.setFont(new Font("Arial Bold", 15));
        summaryTitle.setTextFill(Color.web("#8A5A00"));

        inventoryProgress = new ProgressBar(0);
        inventoryProgress.setPrefWidth(250);

        salesProgress = new ProgressBar(0);
        salesProgress.setPrefWidth(250);

        debtProgress = new ProgressBar(0);
        debtProgress.setPrefWidth(250);

        summaryCard.getChildren().addAll(
                summaryTitle,
                new Label("Inventory Status"), inventoryProgress,
                new Label("Sales Progress"), salesProgress,
                new Label("Debt Monitoring"), debtProgress
        );

        VBox alertsCard = new VBox(6);
        alertsCard.setPadding(new Insets(14));
        alertsCard.setPrefWidth(300);
        alertsCard.setStyle(cardStyle());

        Label alertsTitle = new Label("Store Alerts");
        alertsTitle.setFont(new Font("Arial Bold", 15));
        alertsTitle.setTextFill(Color.web("#8A5A00"));

        alertsList = new VBox(5);
        alertsCard.getChildren().addAll(alertsTitle, alertsList);

        sidePanel.getChildren().addAll(summaryCard, alertsCard);
        lowerSection.getChildren().addAll(tableCard, sidePanel);

        mainContent.getChildren().addAll(title, subtitle, cardsBox, lowerSection);

        return mainContent;
    }

    private VBox createDashboardCard(String title, Label valueLabel, String icon) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(18));
        card.setPrefSize(190, 120);
        card.setStyle(
                "-fx-background-color: #9C6500;" +
                "-fx-border-color: #D89B22;" +
                "-fx-border-width: 2;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;"
        );

        Label iconLabel = new Label(icon);
        iconLabel.setFont(new Font("Arial Bold", 24));
        iconLabel.setTextFill(Color.WHITE);

        Label titleLabel = new Label(title);
        titleLabel.setFont(new Font("Arial", 15));
        titleLabel.setTextFill(Color.WHITE);

        valueLabel.setFont(new Font("Arial Bold", 28));
        valueLabel.setTextFill(Color.WHITE);

        card.getChildren().addAll(iconLabel, titleLabel, valueLabel);
        return card;
    }

    private void refreshDashboard() {
        loadCards();
        loadRecentActivities();
        loadProgressBars();
        loadAlerts();
    }

    private void loadCards() {
        try (Connection conn = Database.connect()) {
            totalItemsValue.setText(String.valueOf(getInt(conn, "SELECT COUNT(*) FROM inventory")));
            todaySalesValue.setText("₱ " + String.format("%.2f", getDouble(conn,
                    "SELECT COALESCE(SUM(amount), 0) FROM sales WHERE DATE(sale_date) = DATE('now')")));
            activeDebtsValue.setText("₱ " + String.format("%.2f", getDouble(conn,
                    "SELECT COALESCE(SUM(active_balance), 0) FROM customers")));
            lowStockValue.setText(String.valueOf(getInt(conn,
                    "SELECT COUNT(*) FROM inventory WHERE stocks <= 5")));
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadRecentActivities() {
        activityList = FXCollections.observableArrayList();

        String salesSql =
                "SELECT sale_date AS date, 'Sale' AS type, item_name AS name, amount AS amount, 'Completed' AS status " +
                "FROM sales ORDER BY sale_date DESC LIMIT 5";

        String debtSql =
                "SELECT date_started AS date, 'Customer Tab' AS type, customer_name AS name, active_balance AS amount, debt_status AS status " +
                "FROM customers WHERE active_balance > 0 ORDER BY date_started DESC LIMIT 5";

        try (Connection conn = Database.connect()) {
            try (PreparedStatement stmt = conn.prepareStatement(salesSql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    activityList.add(new ActivityRecord(
                            rs.getString("date"),
                            rs.getString("type"),
                            rs.getString("name"),
                            "₱ " + String.format("%.2f", rs.getDouble("amount")),
                            rs.getString("status")
                    ));
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(debtSql);
                 ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    activityList.add(new ActivityRecord(
                            rs.getString("date"),
                            rs.getString("type"),
                            rs.getString("name"),
                            "₱ " + String.format("%.2f", rs.getDouble("amount")),
                            rs.getString("status")
                    ));
                }
            }

            activityTable.setItems(activityList);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadProgressBars() {
        try (Connection conn = Database.connect()) {
            int totalItems = getInt(conn, "SELECT COUNT(*) FROM inventory");
            int lowStock = getInt(conn, "SELECT COUNT(*) FROM inventory WHERE stocks <= 5");
            double todaySales = getDouble(conn, "SELECT COALESCE(SUM(amount), 0) FROM sales WHERE DATE(sale_date) = DATE('now')");
            double activeDebts = getDouble(conn, "SELECT COALESCE(SUM(active_balance), 0) FROM customers");

            inventoryProgress.setProgress(totalItems == 0 ? 0 : Math.max(0, 1.0 - ((double) lowStock / totalItems)));
            salesProgress.setProgress(Math.min(todaySales / 1000.0, 1.0));
            debtProgress.setProgress(activeDebts == 0 ? 1.0 : Math.max(0, 1.0 - Math.min(activeDebts / 1000.0, 1.0)));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAlerts() {
        alertsList.getChildren().clear();

        try (Connection conn = Database.connect()) {
            int lowStock = getInt(conn, "SELECT COUNT(*) FROM inventory WHERE stocks <= 5");
            int unpaidTabs = getInt(conn, "SELECT COUNT(*) FROM customers WHERE active_balance > 0");
            int todaySales = getInt(conn, "SELECT COUNT(*) FROM sales WHERE DATE(sale_date) = DATE('now')");

            if (lowStock > 0) {
                alertsList.getChildren().add(new Label("• " + lowStock + " low stock item(s) need attention"));
            } else {
                alertsList.getChildren().add(new Label("• No low stock alerts yet"));
            }

            if (unpaidTabs > 0) {
                alertsList.getChildren().add(new Label("• " + unpaidTabs + " unpaid customer tab(s)"));
            } else {
                alertsList.getChildren().add(new Label("• No unpaid customer tabs yet"));
            }

            if (todaySales > 0) {
                alertsList.getChildren().add(new Label("• " + todaySales + " sale record(s) today"));
            } else {
                alertsList.getChildren().add(new Label("• No sales recorded today"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int getInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double getDouble(Connection conn, String sql) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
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

    public static class ActivityRecord {
        private final SimpleStringProperty date;
        private final SimpleStringProperty type;
        private final SimpleStringProperty name;
        private final SimpleStringProperty amount;
        private final SimpleStringProperty status;

        public ActivityRecord(String date, String type, String name, String amount, String status) {
            this.date = new SimpleStringProperty(date);
            this.type = new SimpleStringProperty(type);
            this.name = new SimpleStringProperty(name);
            this.amount = new SimpleStringProperty(amount);
            this.status = new SimpleStringProperty(status);
        }

        public String getDate() { return date.get(); }
        public String getType() { return type.get(); }
        public String getName() { return name.get(); }
        public String getAmount() { return amount.get(); }
        public String getStatus() { return status.get(); }
    }

    public static void main(String[] args) {
        launch(args);
    }
}