package com.iandjstore.ui;

import com.iandjstore.db.Database;
import javafx.beans.property.*;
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

import java.sql.*;

public class TabLedgerWindow {

    private TableView<CustomerRecord> table;
    private ObservableList<CustomerRecord> customerList;

    private TextField customerNameField;
    private TextField searchField;
    private ComboBox<String> statusFilter;

    public void start(Stage stage) {
        stage.setTitle("I & J Store - Tab Ledger");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F7F7F7;");

        root.setLeft(createSidebar(stage));
        root.setCenter(createMainContent());

        Scene scene = new Scene(root, 1100, 650);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        loadCustomers();
    }

    private VBox createSidebar(Stage stage) {
        VBox sidebar = new VBox(22);
        sidebar.setPadding(new Insets(25, 18, 20, 18));
        sidebar.setPrefWidth(240);
        sidebar.setStyle("-fx-background-color: #8A5A00;");

        ImageView logo = new ImageView(new Image(getClass().getResource("/resources/ijlogo.png").toExternalForm()));
        logo.setFitWidth(120);
        logo.setFitHeight(120);
        logo.setPreserveRatio(true);

        StackPane logoBox = new StackPane(logo);
        logoBox.setAlignment(Pos.CENTER);

        Label appTitle = new Label("I & J Store");
        appTitle.setFont(new Font("Arial Bold", 28));
        appTitle.setTextFill(Color.WHITE);
        appTitle.setMaxWidth(Double.MAX_VALUE);
        appTitle.setAlignment(Pos.CENTER);

        Button dashboardBtn = createMenuButton("Dashboard");
        Button inventoryBtn = createMenuButton("Inventory");
        Button salesBtn = createMenuButton("Sales Ledger");
        Button tabBtn = createActiveMenuButton("Tab Ledger");
        Button settingsBtn = createMenuButton("Settings");
        Button signOutBtn = createMenuButton("Sign Out");

        dashboardBtn.setOnAction(e -> new DashboardWindow().start(stage));
        inventoryBtn.setOnAction(e -> new InventoryWindow().start(stage));
        salesBtn.setOnAction(e -> new SalesLedgerWindow().start(stage));
        settingsBtn.setOnAction(e -> new SettingsWindow().start(stage));

        signOutBtn.setOnAction(e -> {
            stage.close();
            new LoginWindow().start(new Stage());
        });

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                logoBox,
                appTitle,
                dashboardBtn,
                inventoryBtn,
                salesBtn,
                tabBtn,
                settingsBtn,
                spacer,
                signOutBtn
        );

        return sidebar;
    }

    private VBox createMainContent() {
        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(25, 30, 25, 30));
        mainContent.setStyle("-fx-background-color: #F7F7F7;");

        Label title = new Label("Tab Ledger");
        title.setFont(new Font("Arial Bold", 38));
        title.setTextFill(Color.web("#8A5A00"));

        Label subtitle = new Label("Manage customers, monitor balances, and view customer debt records.");
        subtitle.setFont(new Font("Arial", 15));
        subtitle.setTextFill(Color.web("#555555"));

        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_RIGHT);

        searchField = new TextField();
        searchField.setPromptText("Search customer...");
        searchField.setPrefWidth(255);

        Button searchButton = createBlueButton("Search");
        searchButton.setOnAction(e -> searchCustomers());

        statusFilter = new ComboBox<>();
        statusFilter.setPromptText("Filter by Status");
        statusFilter.setPrefWidth(220);
        statusFilter.getItems().addAll("All", "Clear", "Unpaid", "Partial");

        Button filterButton = createGoldButton("Show Only");
        filterButton.setOnAction(e -> filterCustomers());

        topBar.getChildren().addAll(searchField, searchButton, statusFilter, filterButton);

        HBox body = new HBox(14);
        VBox.setVgrow(body, Priority.ALWAYS);

        VBox leftColumn = new VBox(10);
        leftColumn.setPrefWidth(255);
        leftColumn.setMinWidth(255);

        VBox customerCard = new VBox(7);
        customerCard.setPadding(new Insets(14));
        customerCard.setPrefWidth(255);
        customerCard.setStyle(cardStyle());

        Label customerTitle = new Label("Customer Info");
        customerTitle.setFont(new Font("Arial Bold", 16));
        customerTitle.setTextFill(Color.web("#8A5A00"));

        Label nameLabel = new Label("Customer Name");
        customerNameField = new TextField();
        customerNameField.setPromptText("Enter customer name");
        customerNameField.setPrefWidth(220);

        Button addButton = createGreenButton("Add Customer");
        Button editButton = createGoldWideButton("Edit Customer");
        Button deleteButton = createRedButton("Delete Customer");

        addButton.setOnAction(e -> addCustomer());
        editButton.setOnAction(e -> editCustomer());
        deleteButton.setOnAction(e -> deleteCustomer());

        customerCard.getChildren().addAll(
                customerTitle,
                nameLabel,
                customerNameField,
                addButton,
                editButton,
                deleteButton
        );

        VBox actionCard = new VBox(7);
        actionCard.setPadding(new Insets(14));
        actionCard.setPrefWidth(255);
        actionCard.setStyle(cardStyle());

        Label actionTitle = new Label("Debt Action");
        actionTitle.setFont(new Font("Arial Bold", 16));
        actionTitle.setTextFill(Color.web("#8A5A00"));

        Button viewDebtButton = createBlueWideButton("View Customer Debt List");
        Button payDebtButton = createGreenButton("Pay Debt");
        Button deleteDebtButton = createRedButton("Delete Customer Debt");

        viewDebtButton.setOnAction(e -> openCustomerDebtWindow());
        payDebtButton.setOnAction(e -> openCustomerDebtWindow());
        deleteDebtButton.setOnAction(e -> clearCustomerDebt());

        actionCard.getChildren().addAll(
                actionTitle,
                viewDebtButton,
                payDebtButton,
                deleteDebtButton
        );

        leftColumn.getChildren().addAll(customerCard, actionCard);

        VBox tableCard = new VBox(9);
        tableCard.setPadding(new Insets(14));
        tableCard.setStyle(cardStyle());
        HBox.setHgrow(tableCard, Priority.ALWAYS);

        Label tableTitle = new Label("Customer Tab Records");
        tableTitle.setFont(new Font("Arial Bold", 18));
        tableTitle.setTextFill(Color.web("#8A5A00"));

        table = new TableView<>();
        table.setPrefHeight(430);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<CustomerRecord, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setVisible(false);
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<CustomerRecord, String> nameColumn = new TableColumn<>("Customer Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));

        TableColumn<CustomerRecord, Double> balanceColumn = new TableColumn<>("Active Balance");
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("activeBalance"));

        TableColumn<CustomerRecord, String> statusColumn = new TableColumn<>("Debt Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("debtStatus"));

        TableColumn<CustomerRecord, String> dateColumn = new TableColumn<>("Date Started");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("dateStarted"));

        table.getColumns().addAll(idColumn, nameColumn, balanceColumn, statusColumn, dateColumn);

        table.setOnMouseClicked(e -> {
            CustomerRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                customerNameField.setText(selected.getCustomerName());
            }
        });

        tableCard.getChildren().addAll(tableTitle, table);
        body.getChildren().addAll(leftColumn, tableCard);

        mainContent.getChildren().addAll(title, subtitle, topBar, body);
        return mainContent;
    }

    private void loadCustomers() {
        customerList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM customers ORDER BY id DESC";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                customerList.add(new CustomerRecord(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        rs.getDouble("active_balance"),
                        rs.getString("debt_status"),
                        rs.getString("date_started")
                ));
            }

            table.setItems(customerList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load customers.");
            e.printStackTrace();
        }
    }

    private void addCustomer() {
        String name = customerNameField.getText().trim();

        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Name", "Please enter customer name.");
            return;
        }

        String sql = "INSERT INTO customers (customer_name, active_balance, debt_status, date_started) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setDouble(2, 0);
            pstmt.setString(3, "N/A");
            pstmt.setString(4, "N/A");
            pstmt.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Registration Complete", name + " has been successfully added to your Tab Ledger!");
            customerNameField.clear();
            loadCustomers();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add customer.");
            e.printStackTrace();
        }
    }

    private void editCustomer() {
        CustomerRecord selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a customer to edit.");
            return;
        }

        String name = customerNameField.getText().trim();

        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Name", "Please enter customer name.");
            return;
        }

        String sql = "UPDATE customers SET customer_name = ? WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setInt(2, selected.getId());
            pstmt.executeUpdate();

            showAlert(Alert.AlertType.INFORMATION, "Updated", "Customer information updated.");
            customerNameField.clear();
            loadCustomers();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update customer.");
            e.printStackTrace();
        }
    }

    private void deleteCustomer() {
        CustomerRecord selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a customer to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete customer '" + selected.getCustomerName() + "'?\n\nThis will also delete their debt records.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try (Connection conn = Database.connect()) {
                conn.setAutoCommit(false);

                try (PreparedStatement debtStmt = conn.prepareStatement("DELETE FROM customer_debts WHERE customer_id = ?")) {
                    debtStmt.setInt(1, selected.getId());
                    debtStmt.executeUpdate();
                }

                try (PreparedStatement customerStmt = conn.prepareStatement("DELETE FROM customers WHERE id = ?")) {
                    customerStmt.setInt(1, selected.getId());
                    customerStmt.executeUpdate();
                }

                conn.commit();

                showAlert(Alert.AlertType.INFORMATION, "Deleted", "Customer deleted successfully.");
                customerNameField.clear();
                loadCustomers();

            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete customer.");
                e.printStackTrace();
            }
        }
    }

    private void openCustomerDebtWindow() {
        CustomerRecord selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a customer first.");
            return;
        }

        new CustomerDebtWindow(selected.getId(), selected.getCustomerName()).start(new Stage());
    }

    private void clearCustomerDebt() {
        CustomerRecord selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a customer first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Clear Debt");
        confirm.setHeaderText(null);
        confirm.setContentText("Clear all debt records for " + selected.getCustomerName() + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            try (Connection conn = Database.connect()) {
                conn.setAutoCommit(false);

                try (PreparedStatement deleteStmt = conn.prepareStatement("DELETE FROM customer_debts WHERE customer_id = ?")) {
                    deleteStmt.setInt(1, selected.getId());
                    deleteStmt.executeUpdate();
                }

                try (PreparedStatement updateStmt = conn.prepareStatement(
                        "UPDATE customers SET active_balance = 0, debt_status = 'Clear', date_started = 'N/A' WHERE id = ?")) {
                    updateStmt.setInt(1, selected.getId());
                    updateStmt.executeUpdate();
                }

                conn.commit();

                showAlert(Alert.AlertType.INFORMATION, "Debt Cleared", "Customer debt cleared successfully.");
                loadCustomers();

            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to clear debt.");
                e.printStackTrace();
            }
        }
    }

    private void searchCustomers() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadCustomers();
            return;
        }

        customerList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM customers WHERE customer_name LIKE ? ORDER BY id DESC";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                customerList.add(new CustomerRecord(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        rs.getDouble("active_balance"),
                        rs.getString("debt_status"),
                        rs.getString("date_started")
                ));
            }

            table.setItems(customerList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Search failed.");
            e.printStackTrace();
        }
    }

    private void filterCustomers() {
        String status = statusFilter.getValue();

        if (status == null || status.equals("All")) {
            loadCustomers();
            return;
        }

        customerList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM customers WHERE debt_status = ? ORDER BY id DESC";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                customerList.add(new CustomerRecord(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        rs.getDouble("active_balance"),
                        rs.getString("debt_status"),
                        rs.getString("date_started")
                ));
            }

            table.setItems(customerList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Filter failed.");
            e.printStackTrace();
        }
    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(200);
        button.setPrefHeight(48);
        button.setAlignment(Pos.CENTER);
        button.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");
        return button;
    }

    private Button createActiveMenuButton(String text) {
        Button button = createMenuButton(text);
        button.setStyle("-fx-background-color: #C28A1A; -fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 8;");
        return button;
    }

    private Button createBlueButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(135);
        button.setPrefHeight(32);
        button.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createGoldButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(140);
        button.setPrefHeight(32);
        button.setStyle("-fx-background-color: #C28A1A; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createGreenButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(32);
        button.setStyle("-fx-background-color: #2E8B57; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createGoldWideButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(32);
        button.setStyle("-fx-background-color: #C28A1A; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createRedButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(32);
        button.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createBlueWideButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(32);
        button.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;");
        return button;
    }

    private String cardStyle() {
        return "-fx-background-color: white; -fx-border-color: #D6D6D6; -fx-border-width: 1; -fx-background-radius: 8; -fx-border-radius: 8;";
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class CustomerRecord {
        private final IntegerProperty id;
        private final StringProperty customerName;
        private final DoubleProperty activeBalance;
        private final StringProperty debtStatus;
        private final StringProperty dateStarted;

        public CustomerRecord(int id, String customerName, double activeBalance, String debtStatus, String dateStarted) {
            this.id = new SimpleIntegerProperty(id);
            this.customerName = new SimpleStringProperty(customerName);
            this.activeBalance = new SimpleDoubleProperty(activeBalance);
            this.debtStatus = new SimpleStringProperty(debtStatus);
            this.dateStarted = new SimpleStringProperty(dateStarted);
        }

        public int getId() {
            return id.get();
        }

        public String getCustomerName() {
            return customerName.get();
        }

        public double getActiveBalance() {
            return activeBalance.get();
        }

        public String getDebtStatus() {
            return debtStatus.get();
        }

        public String getDateStarted() {
            return dateStarted.get();
        }
    }
}