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

public class InventoryWindow extends Application {

    private TableView<InventoryItem> table;
    private ObservableList<InventoryItem> inventoryList;

    private TextField itemNameField;
    private ComboBox<String> categoryBox;
    private TextField priceField;
    private TextField stockField;
    private TextField searchField;
    private ComboBox<String> categoryFilter;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("I & J Store - Inventory");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F7F7F7;");

        VBox sidebar = createSidebar(primaryStage);
        VBox mainContent = createInventoryContent();

        root.setLeft(sidebar);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1100, 650);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();

        loadInventory();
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
        Button inventoryBtn = createActiveMenuButton("Inventory");
        Button salesBtn = createMenuButton("Sales Ledger");
        Button tabBtn = createMenuButton("Tab Ledger");
        Button settingsBtn = createMenuButton("Settings");
        Button signOutBtn = createMenuButton("Sign Out");

        dashboardBtn.setOnAction(e -> openDashboard(stage));
        salesBtn.setOnAction(e -> openSales(stage));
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

    private VBox createInventoryContent() {
        VBox mainContent = new VBox(10);
        mainContent.setPadding(new Insets(22, 32, 22, 32));
        mainContent.setStyle("-fx-background-color: #F7F7F7;");

        Label title = new Label("Inventory");
        title.setFont(new Font("Arial Bold", 36));
        title.setTextFill(Color.web("#8A5A00"));

        Label subtitle = new Label("Manage store items, categories, prices, and available stocks.");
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

        searchButton.setOnAction(e -> searchInventory());
        filterButton.setOnAction(e -> filterInventory());

        topBar.getChildren().addAll(searchField, searchButton, categoryFilter, filterButton);

        HBox contentBox = new HBox(16);

        VBox formCard = new VBox(6);
        formCard.setPadding(new Insets(14));
        formCard.setPrefWidth(290);
        formCard.setStyle(cardStyle());

        Label formTitle = new Label("Item Info");
        formTitle.setFont(new Font("Arial Bold", 15));
        formTitle.setTextFill(Color.web("#8A5A00"));

        Label itemNameLabel = new Label("Item Name");
        itemNameField = new TextField();
        itemNameField.setPromptText("Enter item name");
        itemNameField.setPrefWidth(240);

        Label categoryLabel = new Label("Category");
        categoryBox = new ComboBox<>();
        categoryBox.setPromptText("Select category");
        categoryBox.setPrefWidth(240);
        categoryBox.getItems().addAll("Rice", "Cooking Essentials", "Drinks", "Snacks/Foods", "Cleaning Essentials", "Packaging & Disposables");

        Label priceLabel = new Label("Item Price");
        priceField = new TextField();
        priceField.setPromptText("Enter price");
        priceField.setPrefWidth(240);

        Label stockLabel = new Label("Item Stocks");
        stockField = new TextField();
        stockField.setPromptText("Enter stocks");
        stockField.setPrefWidth(240);

        Button addButton = createGreenButton("Add Item");
        Button editButton = createGoldWideButton("Edit Item");
        Button deleteButton = createRedButton("Delete Item");

        addButton.setOnAction(e -> addItem());
        editButton.setOnAction(e -> editItem());
        deleteButton.setOnAction(e -> deleteItem());

        formCard.getChildren().addAll(
                formTitle,
                itemNameLabel, itemNameField,
                categoryLabel, categoryBox,
                priceLabel, priceField,
                stockLabel, stockField,
                addButton, editButton, deleteButton
        );

        VBox tableCard = new VBox(10);
        tableCard.setPadding(new Insets(14));
        tableCard.setPrefWidth(720);
        tableCard.setStyle(cardStyle());

        Label tableTitle = new Label("Inventory List");
        tableTitle.setFont(new Font("Arial Bold", 15));
        tableTitle.setTextFill(Color.web("#8A5A00"));

        table = new TableView<>();
        table.setPrefSize(690, 455);

        TableColumn<InventoryItem, String> itemColumn = new TableColumn<>("Item Name");
        itemColumn.setPrefWidth(230);
        itemColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));

        TableColumn<InventoryItem, String> categoryColumn = new TableColumn<>("Category");
        categoryColumn.setPrefWidth(170);
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<InventoryItem, Double> priceColumn = new TableColumn<>("Price (₱)");
        priceColumn.setPrefWidth(140);
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<InventoryItem, Integer> stockColumn = new TableColumn<>("Stocks");
        stockColumn.setPrefWidth(150);
        stockColumn.setCellValueFactory(new PropertyValueFactory<>("stocks"));

        table.getColumns().addAll(itemColumn, categoryColumn, priceColumn, stockColumn);

        table.setOnMouseClicked(e -> fillFieldsFromSelectedRow());

        tableCard.getChildren().addAll(tableTitle, table);

        contentBox.getChildren().addAll(formCard, tableCard);
        mainContent.getChildren().addAll(title, subtitle, topBar, contentBox);

        return mainContent;
    }

    private void loadInventory() {
        inventoryList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM inventory";

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                inventoryList.add(new InventoryItem(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("stocks")
                ));
            }

            table.setItems(inventoryList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load inventory.");
            e.printStackTrace();
        }
    }

    private void addItem() {
        String itemName = itemNameField.getText().trim();
        String category = categoryBox.getValue();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        if (itemName.isEmpty() || category == null || priceText.isEmpty() || stockText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Information", "Please fill in all fields.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int stocks = Integer.parseInt(stockText);

            String sql = "INSERT INTO inventory (item_name, category, price, stocks) VALUES (?, ?, ?, ?)";

            try (Connection conn = Database.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, itemName);
                pstmt.setString(2, category);
                pstmt.setDouble(3, price);
                pstmt.setInt(4, stocks);
                pstmt.executeUpdate();

                showAlert(Alert.AlertType.INFORMATION, "Success", "Item added successfully.");
                clearFields();
                loadInventory();
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Price and stocks must be numbers.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add item.");
            e.printStackTrace();
        }
    }

    private void editItem() {
        InventoryItem selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an item to edit.");
            return;
        }

        String itemName = itemNameField.getText().trim();
        String category = categoryBox.getValue();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        if (itemName.isEmpty() || category == null || priceText.isEmpty() || stockText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Information", "Please fill in all fields.");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int stocks = Integer.parseInt(stockText);

            String sql = "UPDATE inventory SET item_name = ?, category = ?, price = ?, stocks = ? WHERE id = ?";

            try (Connection conn = Database.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, itemName);
                pstmt.setString(2, category);
                pstmt.setDouble(3, price);
                pstmt.setInt(4, stocks);
                pstmt.setInt(5, selected.getId());
                pstmt.executeUpdate();

                showAlert(Alert.AlertType.INFORMATION, "Success", "Item updated successfully.");
                clearFields();
                loadInventory();
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Input", "Price and stocks must be numbers.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update item.");
            e.printStackTrace();
        }
    }

    private void deleteItem() {
        InventoryItem selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select an item to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete selected item?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            String sql = "DELETE FROM inventory WHERE id = ?";

            try (Connection conn = Database.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, selected.getId());
                pstmt.executeUpdate();

                showAlert(Alert.AlertType.INFORMATION, "Success", "Item deleted successfully.");
                clearFields();
                loadInventory();

            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete item.");
                e.printStackTrace();
            }
        }
    }

    private void searchInventory() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadInventory();
            return;
        }

        inventoryList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM inventory WHERE item_name LIKE ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + keyword + "%");

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                inventoryList.add(new InventoryItem(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("stocks")
                ));
            }

            table.setItems(inventoryList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Search failed.");
            e.printStackTrace();
        }
    }

    private void filterInventory() {
        String category = categoryFilter.getValue();

        if (category == null || category.equals("All")) {
            loadInventory();
            return;
        }

        inventoryList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM inventory WHERE category = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, category);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                inventoryList.add(new InventoryItem(
                        rs.getInt("id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("stocks")
                ));
            }

            table.setItems(inventoryList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Filter failed.");
            e.printStackTrace();
        }
    }

    private void fillFieldsFromSelectedRow() {
        InventoryItem selected = table.getSelectionModel().getSelectedItem();

        if (selected != null) {
            itemNameField.setText(selected.getItemName());
            categoryBox.setValue(selected.getCategory());
            priceField.setText(String.valueOf(selected.getPrice()));
            stockField.setText(String.valueOf(selected.getStocks()));
        }
    }

    private void clearFields() {
        itemNameField.clear();
        categoryBox.setValue(null);
        priceField.clear();
        stockField.clear();
    }

    private void openDashboard(Stage stage) {
        try {
            new DashboardWindow().start(stage);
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

    public static class InventoryItem {
        private final IntegerProperty id;
        private final StringProperty itemName;
        private final StringProperty category;
        private final DoubleProperty price;
        private final IntegerProperty stocks;

        public InventoryItem(int id, String itemName, String category, double price, int stocks) {
            this.id = new SimpleIntegerProperty(id);
            this.itemName = new SimpleStringProperty(itemName);
            this.category = new SimpleStringProperty(category);
            this.price = new SimpleDoubleProperty(price);
            this.stocks = new SimpleIntegerProperty(stocks);
        }

        public int getId() {
            return id.get();
        }

        public String getItemName() {
            return itemName.get();
        }

        public String getCategory() {
            return category.get();
        }

        public double getPrice() {
            return price.get();
        }

        public int getStocks() {
            return stocks.get();
        }
    }
}