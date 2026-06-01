package com.iandjstore.ui;

import com.iandjstore.db.Database;
import javafx.application.Application;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SalesLedgerWindow extends Application {

    private TableView<SaleRecord> table;
    private ObservableList<SaleRecord> salesList;

    private TextField itemNameField;
    private ComboBox<String> categoryBox;
    private TextField priceField;
    private TextField quantityField;
    private TextField searchField;
    private ComboBox<String> categoryFilter;
    private ComboBox<String> historyBox;
    private Label totalAmountLabel;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("I & J Store - Sales Ledger");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F7F7F7;");

        root.setLeft(createSidebar(primaryStage));
        root.setCenter(createSalesContent());

        Scene scene = new Scene(root, 1100, 650);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        loadSales();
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

        Button dashboardBtn = createMenuButton("Dashboard");
        Button inventoryBtn = createMenuButton("Inventory");
        Button salesBtn = createActiveMenuButton("Sales Ledger");
        Button tabBtn = createMenuButton("Tab Ledger");
        Button settingsBtn = createMenuButton("Settings");
        Button signOutBtn = createMenuButton("Sign Out");

        dashboardBtn.setOnAction(e -> openDashboard(stage));
        inventoryBtn.setOnAction(e -> openInventory(stage));
        tabBtn.setOnAction(e -> openTab(stage));
        settingsBtn.setOnAction(e -> openSettings(stage));
        signOutBtn.setOnAction(e -> {
            try {
                Stage loginStage = new Stage();
                new LoginWindow().start(loginStage);
                stage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        sidebar.getChildren().addAll(
                logo, appTitle, dashboardBtn, inventoryBtn,
                salesBtn, tabBtn, settingsBtn, signOutBtn
        );

        return sidebar;
    }

    private VBox createSalesContent() {
        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(22, 32, 22, 32));
        mainContent.setStyle("-fx-background-color: #F7F7F7;");

        Label title = new Label("Sales Ledger");
        title.setFont(new Font("Arial Bold", 36));
        title.setTextFill(Color.web("#8A5A00"));

        Label subtitle = new Label("Record sold items, track sales, and calculate total income.");
        subtitle.setFont(new Font("Arial", 14));
        subtitle.setTextFill(Color.web("#666666"));

        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_RIGHT);

        searchField = new TextField();
        searchField.setPromptText("Search item...");
        searchField.setPrefWidth(250);

        Button searchButton = createBlueButton("Search");

        categoryFilter = new ComboBox<>();
        categoryFilter.setPromptText("Categories");
        categoryFilter.setPrefWidth(190);
        categoryFilter.getItems().addAll("All", "Rice", "Cooking Essentials", "Drinks", "Snacks/Foods", "Cleaning Essentials", "Packaging & Disposables");

        Button filterButton = createGoldButton("Show Only");

        searchButton.setOnAction(e -> searchSales());
        filterButton.setOnAction(e -> filterSales());

        topBar.getChildren().addAll(searchField, searchButton, categoryFilter, filterButton);

        HBox contentBox = new HBox(16);

        VBox leftPanel = new VBox(8);
        leftPanel.setPrefWidth(290);

        VBox formCard = new VBox(5);
        formCard.setPadding(new Insets(12));
        formCard.setPrefWidth(290);
        formCard.setStyle(cardStyle());

        Label formTitle = new Label("Add Sale");
        formTitle.setFont(new Font("Arial Bold", 14));
        formTitle.setTextFill(Color.web("#8A5A00"));

        itemNameField = new TextField();
        itemNameField.setPromptText("Enter item name");

        categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Select category");
        categoryBox.setPrefWidth(240);
        categoryBox.getItems().addAll("Rice", "Cooking Essentials", "Drinks", "Snacks/Foods", "Cleaning Essentials", "Packaging & Disposables");

        priceField = new TextField();
        priceField.setPromptText("Enter price");

        quantityField = new TextField();
        quantityField.setPromptText("Enter quantity sold");

        Button addButton = createGreenButton("Add Sale");
        Button deleteButton = createRedButton("Delete Sale");

        addButton.setOnAction(e -> addSale());
        deleteButton.setOnAction(e -> deleteSale());

        formCard.getChildren().addAll(
                formTitle,
                new Label("Item Name"), itemNameField,
                new Label("Category"), categoryBox,
                new Label("Item Price"), priceField,
                new Label("Item Sold"), quantityField,
                addButton, deleteButton
        );

        VBox summaryCard = new VBox(5);
        summaryCard.setPadding(new Insets(12));
        summaryCard.setPrefWidth(290);
        summaryCard.setStyle(cardStyle());

        Label summaryTitle = new Label("Business Summary");
        summaryTitle.setFont(new Font("Arial Bold", 14));
        summaryTitle.setTextFill(Color.web("#8A5A00"));

        historyBox = new ComboBox<>();
        historyBox.setPrefWidth(240);
        historyBox.getItems().addAll("Current Day", "This Week", "This Month", "This Year");
        historyBox.setValue("Current Day");

        Button calculateButton = createGoldWideButton("Calculate");
        calculateButton.setOnAction(e -> calculateTotal());

        totalAmountLabel = new Label("₱ 0.00");
        totalAmountLabel.setFont(new Font("Arial Bold", 24));
        totalAmountLabel.setTextFill(Color.web("#2E8B57"));

        summaryCard.getChildren().addAll(
                summaryTitle,
                new Label("Business History"),
                historyBox,
                calculateButton,
                new Label("Total Sold Amount"),
                totalAmountLabel
        );

        leftPanel.getChildren().addAll(formCard, summaryCard);

        VBox tableCard = new VBox(7);
        tableCard.setPadding(new Insets(12));
        tableCard.setPrefWidth(720);
        tableCard.setStyle(cardStyle());

        Label tableTitle = new Label("Sales Records");
        tableTitle.setFont(new Font("Arial Bold", 14));
        tableTitle.setTextFill(Color.web("#8A5A00"));

        table = new TableView<>();
        table.setPrefSize(690, 435);

        TableColumn<SaleRecord, String> itemColumn = new TableColumn<>("Item Name");
        itemColumn.setPrefWidth(150);
        itemColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));

        TableColumn<SaleRecord, Integer> soldColumn = new TableColumn<>("Item Sold");
        soldColumn.setPrefWidth(110);
        soldColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        TableColumn<SaleRecord, String> categoryColumn = new TableColumn<>("Category");
        categoryColumn.setPrefWidth(130);
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<SaleRecord, Double> amountColumn = new TableColumn<>("Total Amount (₱)");
        amountColumn.setPrefWidth(150);
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<SaleRecord, String> dateColumn = new TableColumn<>("Time and Date");
        dateColumn.setPrefWidth(150);
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("saleDate"));

        table.getColumns().addAll(itemColumn, soldColumn, categoryColumn, amountColumn, dateColumn);

        tableCard.getChildren().addAll(tableTitle, table);
        contentBox.getChildren().addAll(leftPanel, tableCard);
        mainContent.getChildren().addAll(title, subtitle, topBar, contentBox);

        return mainContent;
    }

    private void loadSales() {
        salesList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM sales";

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                salesList.add(new SaleRecord(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("sale_date")
                ));
            }

            table.setItems(salesList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load sales.");
            e.printStackTrace();
        }
    }

    private void addSale() {
        String itemName = itemNameField.getText().trim();
        String category = categoryBox.getValue();
        String priceText = priceField.getText().trim();
        String quantityText = quantityField.getText().trim();

        if (itemName.isEmpty() || category == null || priceText.isEmpty() || quantityText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Information", "Please fill in all fields.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int quantity = Integer.parseInt(quantityText);
            double amount = price * quantity;

            String checkSql = "SELECT stocks FROM inventory WHERE item_name = ? AND category = ?";
            String updateSql = "UPDATE inventory SET stocks = stocks - ? WHERE item_name = ? AND category = ?";
            String insertSql = "INSERT INTO sales (item_name, quantity, category, amount, sale_date) VALUES (?, ?, ?, ?, ?)";

            try (Connection conn = Database.connect()) {
                conn.setAutoCommit(false);

                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setString(1, itemName);
                    checkStmt.setString(2, category);

                    ResultSet rs = checkStmt.executeQuery();

                    if (!rs.next()) {
                        showAlert(Alert.AlertType.WARNING, "Not Found", "This item doesn't exist in your inventory.");
                        conn.rollback();
                        return;
                    }

                    int currentStock = rs.getInt("stocks");

                    if (quantity <= 0) {
                        showAlert(Alert.AlertType.WARNING, "Invalid Quantity", "Quantity must be greater than zero.");
                        conn.rollback();
                        return;
                    }

                    if (currentStock < quantity) {
                        showAlert(Alert.AlertType.WARNING, "Not Enough Stock", "Not enough stocks available.");
                        conn.rollback();
                        return;
                    }
                }

                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setInt(1, quantity);
                    updateStmt.setString(2, itemName);
                    updateStmt.setString(3, category);
                    updateStmt.executeUpdate();
                }

                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, itemName);
                    insertStmt.setInt(2, quantity);
                    insertStmt.setString(3, category);
                    insertStmt.setDouble(4, amount);
                    insertStmt.setString(5, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                    insertStmt.executeUpdate();
                }

                conn.commit();

                showAlert(Alert.AlertType.INFORMATION, "Success", "Sale recorded successfully.");
                clearFields();
                loadSales();

            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to record sale.");
                e.printStackTrace();
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Price and quantity must be numbers.");
        }
    }

    private void deleteSale() {
        SaleRecord selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a sale to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete selected sale and return the item stock?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String deleteSql = "DELETE FROM sales WHERE id = ?";
            String updateStockSql = "UPDATE inventory SET stocks = stocks + ? WHERE item_name = ? AND category = ?";

            try (Connection conn = Database.connect()) {
                conn.setAutoCommit(false);

                try (PreparedStatement updateStmt = conn.prepareStatement(updateStockSql)) {
                    updateStmt.setInt(1, selected.getQuantity());
                    updateStmt.setString(2, selected.getItemName());
                    updateStmt.setString(3, selected.getCategory());
                    updateStmt.executeUpdate();
                }

                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setInt(1, selected.getId());
                    deleteStmt.executeUpdate();
                }

                conn.commit();

                showAlert(Alert.AlertType.INFORMATION, "Success", "Sale deleted successfully.");
                loadSales();

            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete sale.");
                e.printStackTrace();
            }
        }
    }

    private void calculateTotal() {
        String selected = historyBox.getValue();
        String sql;

        if ("This Week".equals(selected)) {
            sql = "SELECT SUM(amount) FROM sales WHERE sale_date >= datetime('now', '-7 days')";
        } else if ("This Month".equals(selected)) {
            sql = "SELECT SUM(amount) FROM sales WHERE strftime('%Y-%m', sale_date) = strftime('%Y-%m', 'now')";
        } else if ("This Year".equals(selected)) {
            sql = "SELECT SUM(amount) FROM sales WHERE strftime('%Y', sale_date) = strftime('%Y', 'now')";
        } else {
            sql = "SELECT SUM(amount) FROM sales WHERE date(sale_date) = date('now')";
        }

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            double total = rs.getDouble(1);
            totalAmountLabel.setText(String.format("₱ %.2f", total));

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to calculate total.");
            e.printStackTrace();
        }
    }

    private void searchSales() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadSales();
            return;
        }

        salesList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM sales WHERE item_name LIKE ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                salesList.add(new SaleRecord(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("sale_date")
                ));
            }

            table.setItems(salesList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Search failed.");
            e.printStackTrace();
        }
    }

    private void filterSales() {
        String category = categoryFilter.getValue();

        if (category == null || category.equals("All")) {
            loadSales();
            return;
        }

        salesList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM sales WHERE category = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                salesList.add(new SaleRecord(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getInt("quantity"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getString("sale_date")
                ));
            }

            table.setItems(salesList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Filter failed.");
            e.printStackTrace();
        }
    }

    private void clearFields() {
        itemNameField.clear();
        categoryBox.setValue(null);
        priceField.clear();
        quantityField.clear();
    }

    private void openDashboard(Stage stage) {
        try { new DashboardWindow().start(stage); } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void openInventory(Stage stage) {
        try { new InventoryWindow().start(stage); } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void openTab(Stage stage) {
        try { new TabLedgerWindow().start(stage); } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void openSettings(Stage stage) {
        try { new SettingsWindow().start(stage); } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
        button.setStyle("-fx-background-color: transparent;-fx-text-fill: white;-fx-font-size: 16px;-fx-font-weight: bold;-fx-padding: 0;");
        return button;
    }

    private Button createActiveMenuButton(String text) {
        Button button = createMenuButton(text);
        button.setStyle("-fx-background-color: #C28A1A;-fx-text-fill: white;-fx-font-size: 16px;-fx-font-weight: bold;-fx-padding: 0;-fx-background-radius: 8;");
        return button;
    }

    private Button createBlueButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(110);
        button.setStyle("-fx-background-color: #1E90FF; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createGoldButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(120);
        button.setStyle("-fx-background-color: #C28A1A; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createGoldWideButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(240);
        button.setStyle("-fx-background-color: #C28A1A; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createGreenButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(240);
        button.setStyle("-fx-background-color: #2E8B57; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    private Button createRedButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(240);
        button.setStyle("-fx-background-color: #D32F2F; -fx-text-fill: white; -fx-font-weight: bold;");
        return button;
    }

    public static class SaleRecord {
        private final IntegerProperty id;
        private final StringProperty itemName;
        private final IntegerProperty quantity;
        private final StringProperty category;
        private final DoubleProperty amount;
        private final StringProperty saleDate;

        public SaleRecord(int id, String itemName, int quantity, String category, double amount, String saleDate) {
            this.id = new SimpleIntegerProperty(id);
            this.itemName = new SimpleStringProperty(itemName);
            this.quantity = new SimpleIntegerProperty(quantity);
            this.category = new SimpleStringProperty(category);
            this.amount = new SimpleDoubleProperty(amount);
            this.saleDate = new SimpleStringProperty(saleDate);
        }

        public int getId() { return id.get(); }
        public String getItemName() { return itemName.get(); }
        public int getQuantity() { return quantity.get(); }
        public String getCategory() { return category.get(); }
        public double getAmount() { return amount.get(); }
        public String getSaleDate() { return saleDate.get(); }
    }

    public static void main(String[] args) {
        launch(args);
    }
}