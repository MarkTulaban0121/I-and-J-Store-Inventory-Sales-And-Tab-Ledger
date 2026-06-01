package com.iandjstore.ui;

import com.iandjstore.db.Database;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CustomerDebtWindow {

    private final int customerId;
    private final String customerName;

    private TableView<DebtRecord> table;
    private ObservableList<DebtRecord> debtList;

    private TextField itemNameField;
    private ComboBox<String> categoryBox;
    private TextField priceField;
    private TextField paidAmountField;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public CustomerDebtWindow(int customerId, String customerName) {
        this.customerId = customerId;
        this.customerName = customerName;
    }

    public void start(Stage stage) {
        stage.setTitle("I & J Store - Customer Debt List");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #8A5A00;");

        VBox main = new VBox();
        main.setStyle("-fx-background-color: white;");
        main.setPrefSize(950, 600);

        HBox header = new HBox();
        header.setPadding(new Insets(22));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white; -fx-border-color: #D6D6D6;");

        Label title = new Label("Customer's Debt List");
        title.setFont(new Font("Arial Bold", 28));
        title.setTextFill(Color.web("#C28A1A"));
        title.setUnderline(true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label customerLabel = new Label("Customer Name: " + customerName);
        customerLabel.setFont(new Font("Arial Bold", 18));

        header.getChildren().addAll(title, spacer, customerLabel);

        HBox content = new HBox();

        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(16));
        leftPanel.setPrefWidth(230);
        leftPanel.setStyle("-fx-background-color: #F5F5F5; -fx-border-color: #D6D6D6;");

        itemNameField = new TextField();

        categoryBox = new ComboBox<>();
        categoryBox.setPrefWidth(180);
        categoryBox.getItems().addAll(
                "Rice",
                "Cooking Essentials",
                "Drinks",
                "Snacks/Foods",
                "Cleaning Essentials",
                "Packaging & Disposables"
        );

        priceField = new TextField();
        paidAmountField = new TextField();

        Button addItemButton = createSmallButton("Add Item +");
        Button payDebtButton = createSmallButton("Pay Debt");
        Button deleteDebtButton = createWideButton("Delete Customer Debt");
        Button returnButton = createWideButton("Return");

        addItemButton.setOnAction(e -> addDebtItem());
        payDebtButton.setOnAction(e -> payDebt());
        deleteDebtButton.setOnAction(e -> deleteSelectedDebt());
        returnButton.setOnAction(e -> stage.close());

        Region leftSpacer = new Region();
        VBox.setVgrow(leftSpacer, Priority.ALWAYS);

        leftPanel.getChildren().addAll(
                new Label("Item Name"),
                itemNameField,
                new Label("Category"),
                categoryBox,
                new Label("Price Amount"),
                priceField,
                addItemButton,
                new Label("Paid Amount"),
                paidAmountField,
                payDebtButton,
                deleteDebtButton,
                leftSpacer,
                returnButton
        );

        table = new TableView<>();
        table.setPrefSize(720, 500);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<DebtRecord, Integer> idCol = new TableColumn<>("ID");
        idCol.setVisible(false);
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<DebtRecord, String> dateCol = new TableColumn<>("Date and Time");
        dateCol.setPrefWidth(170);
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dateTime"));

        TableColumn<DebtRecord, String> itemCol = new TableColumn<>("Item");
        itemCol.setPrefWidth(160);
        itemCol.setCellValueFactory(new PropertyValueFactory<>("item"));

        TableColumn<DebtRecord, String> categoryCol = new TableColumn<>("Category");
        categoryCol.setPrefWidth(150);
        categoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<DebtRecord, Double> amountCol = new TableColumn<>("Amount (₱)");
        amountCol.setPrefWidth(120);
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<DebtRecord, Double> balanceCol = new TableColumn<>("Running Balance (₱)");
        balanceCol.setPrefWidth(160);
        balanceCol.setCellValueFactory(new PropertyValueFactory<>("runningBalance"));

        table.getColumns().addAll(idCol, dateCol, itemCol, categoryCol, amountCol, balanceCol);

        content.getChildren().addAll(leftPanel, table);
        main.getChildren().addAll(header, content);
        root.setCenter(main);

        Scene scene = new Scene(root, 950, 600);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        loadDebtRecords();
    }

    private void loadDebtRecords() {
        debtList = FXCollections.observableArrayList();

        String sql = "SELECT * FROM customer_debts WHERE customer_id = ? ORDER BY id ASC";

        double runningBalance = 0;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                double amount = rs.getDouble("amount");
                runningBalance += amount;

                debtList.add(new DebtRecord(
                        rs.getInt("id"),
                        rs.getString("debt_date"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        amount,
                        runningBalance
                ));
            }

            table.setItems(debtList);
            updateCustomerBalance(runningBalance);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load debt records.");
            e.printStackTrace();
        }
    }

    private void addDebtItem() {
        String itemName = itemNameField.getText().trim();
        String category = categoryBox.getValue();
        String priceText = priceField.getText().trim();

        if (itemName.isEmpty() || category == null || priceText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please complete item name, category, and price.");
            return;
        }

        double price;

        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Price", "Price must be a valid number.");
            return;
        }

        if (price <= 0) {
            showAlert(Alert.AlertType.WARNING, "Invalid Price", "Price must be greater than 0.");
            return;
        }

        String debtDate = LocalDateTime.now().format(formatter);

        String sql = "INSERT INTO customer_debts (customer_id, item_name, category, amount, debt_date) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            pstmt.setString(2, itemName);
            pstmt.setString(3, category);
            pstmt.setDouble(4, price);
            pstmt.setString(5, debtDate);
            pstmt.executeUpdate();

            itemNameField.clear();
            categoryBox.setValue(null);
            priceField.clear();

            loadDebtRecords();

            showAlert(Alert.AlertType.INFORMATION, "Success", "Item added to debt list!");

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to add debt item.");
            e.printStackTrace();
        }
    }

    private void payDebt() {
        String paidText = paidAmountField.getText().trim();

        if (paidText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Payment", "Please enter paid amount.");
            return;
        }

        double paidAmount;

        try {
            paidAmount = Double.parseDouble(paidText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Amount", "Paid amount must be a valid number.");
            return;
        }

        if (paidAmount <= 0) {
            showAlert(Alert.AlertType.WARNING, "Invalid Amount", "Paid amount must be greater than 0.");
            return;
        }

        double balance = getCurrentBalance();

        if (balance <= 0) {
            showAlert(Alert.AlertType.INFORMATION, "No Debt", "This customer has no active debt.");
            return;
        }

        if (paidAmount > balance) {
            showAlert(Alert.AlertType.WARNING, "Too Much Payment", "Payment cannot be greater than the current balance.");
            return;
        }

        double remaining = paidAmount;

        try (Connection conn = Database.connect()) {
            conn.setAutoCommit(false);

            String selectSql = "SELECT * FROM customer_debts WHERE customer_id = ? ORDER BY id ASC";

            try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                selectStmt.setInt(1, customerId);
                ResultSet rs = selectStmt.executeQuery();

                while (rs.next() && remaining > 0) {
                    int debtId = rs.getInt("id");
                    double amount = rs.getDouble("amount");

                    if (remaining >= amount) {
                        try (PreparedStatement deleteStmt = conn.prepareStatement("DELETE FROM customer_debts WHERE id = ?")) {
                            deleteStmt.setInt(1, debtId);
                            deleteStmt.executeUpdate();
                        }
                        remaining -= amount;
                    } else {
                        double newAmount = amount - remaining;

                        try (PreparedStatement updateStmt = conn.prepareStatement("UPDATE customer_debts SET amount = ? WHERE id = ?")) {
                            updateStmt.setDouble(1, newAmount);
                            updateStmt.setInt(2, debtId);
                            updateStmt.executeUpdate();
                        }

                        remaining = 0;
                    }
                }
            }

            conn.commit();

            paidAmountField.clear();
            loadDebtRecords();

            showAlert(Alert.AlertType.INFORMATION, "Success", "Payment of ₱" + String.format("%.2f", paidAmount) + " recorded successfully!");

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to process payment.");
            e.printStackTrace();
        }
    }

    private void deleteSelectedDebt() {
        DebtRecord selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a debt record to delete.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.setContentText("Delete '" + selected.getItem() + "' worth ₱" + String.format("%.2f", selected.getAmount()) + "?");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        String sql = "DELETE FROM customer_debts WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, selected.getId());
            pstmt.executeUpdate();

            loadDebtRecords();

            showAlert(Alert.AlertType.INFORMATION, "Deleted", "Debt record deleted successfully.");

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete debt record.");
            e.printStackTrace();
        }
    }

    private double getCurrentBalance() {
        String sql = "SELECT SUM(amount) AS total FROM customer_debts WHERE customer_id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private void updateCustomerBalance(double balance) {
        String status;
        String dateStarted;

        if (balance <= 0) {
            balance = 0;
            status = "Clear";
            dateStarted = "N/A";
        } else {
            status = "Unpaid";
            dateStarted = getFirstDebtDate();
        }

        String sql = "UPDATE customers SET active_balance = ?, debt_status = ?, date_started = ? WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, balance);
            pstmt.setString(2, status);
            pstmt.setString(3, dateStarted);
            pstmt.setInt(4, customerId);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private String getFirstDebtDate() {
        String sql = "SELECT debt_date FROM customer_debts WHERE customer_id = ? ORDER BY id ASC LIMIT 1";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getString("debt_date");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return "N/A";
    }

    private Button createSmallButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(120);
        return button;
    }

    private Button createWideButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(180);
        return button;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class DebtRecord {
        private final IntegerProperty id;
        private final StringProperty dateTime;
        private final StringProperty item;
        private final StringProperty category;
        private final DoubleProperty amount;
        private final DoubleProperty runningBalance;

        public DebtRecord(int id, String dateTime, String item, String category, double amount, double runningBalance) {
            this.id = new SimpleIntegerProperty(id);
            this.dateTime = new SimpleStringProperty(dateTime);
            this.item = new SimpleStringProperty(item);
            this.category = new SimpleStringProperty(category);
            this.amount = new SimpleDoubleProperty(amount);
            this.runningBalance = new SimpleDoubleProperty(runningBalance);
        }

        public int getId() {
            return id.get();
        }

        public String getDateTime() {
            return dateTime.get();
        }

        public String getItem() {
            return item.get();
        }

        public String getCategory() {
            return category.get();
        }

        public double getAmount() {
            return amount.get();
        }

        public double getRunningBalance() {
            return runningBalance.get();
        }
    }
}