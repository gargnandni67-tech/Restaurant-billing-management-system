import java.util.*;
import java.sql.*;

public class RestaurantManager {

    private ArrayList<MenuItem> menu = new ArrayList<>();

    private HashMap<Integer, ArrayList<OrderItem>> tableOrders
            = new HashMap<>();

    private Queue<OrderItem> kitchenQueue = new LinkedList<>();

    private HashMap<OrderItem, Integer> kitchenTables
            = new HashMap<>();

    private double totalSales = 0;
    private int paidBills = 0;

    private HashSet<Integer> foodIds = new HashSet<>();
    private HashMap<Integer, MenuItem> foodMap = new HashMap<>();

    private boolean[] tables = new boolean[10];

    // Load menu from MySQL database
    public RestaurantManager() throws SQLException {

        String sql = "SELECT item_id, item_name, category, price "
                + "FROM menu_items WHERE is_active = TRUE "
                + "ORDER BY item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                MenuItem item = new MenuItem(
                        rs.getInt("item_id"),
                        rs.getString("item_name"),
                        rs.getString("category"),
                        rs.getDouble("price")
                );

                menu.add(item);
                foodIds.add(item.getItemId());
                foodMap.put(item.getItemId(), item);
            }
        }
    }

    // Add food item using JDBC INSERT
    public void addItem(MenuItem item) {

        if (foodIds.contains(item.getItemId())) {

            System.out.println("Food ID already exists!");
            return;
        }

        String sql = "INSERT INTO menu_items "
                + "(item_id, item_name, category, price, is_active) "
                + "VALUES (?, ?, ?, ?, TRUE)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.getItemId());
            ps.setString(2, item.getItemName());
            ps.setString(3, item.getCategory());
            ps.setDouble(4, item.getPrice());

            ps.executeUpdate();

            menu.add(item);
            foodIds.add(item.getItemId());
            foodMap.put(item.getItemId(), item);

            System.out.println("Item added successfully!");

        } catch (SQLIntegrityConstraintViolationException e) {

            System.out.println(
                    "Food ID already exists or is retired. Use a new ID."
            );

        } catch (SQLException e) {

            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Display menu
    public void displayMenu() {

        System.out.println("\n========== RESTAURANT MENU ==========");

        System.out.printf("%-8s %-20s %-15s %s%n",
                "ID", "Name", "Category", "Price");

        for (MenuItem item : menu) {
            item.displayItem();
        }
    }

    // Search food using HashMap
    public MenuItem searchItem(int id) {

        return foodMap.get(id);
    }

    // Update food using JDBC UPDATE
    public void updateItem(int id, String name,
                           String category, double price) {

        MenuItem oldItem = foodMap.get(id);

        if (oldItem == null) {

            System.out.println("Food item not found!");
            return;
        }

        String sql = "UPDATE menu_items "
                + "SET item_name=?, category=?, price=? "
                + "WHERE item_id=? AND is_active=TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, category);
            ps.setDouble(3, price);
            ps.setInt(4, id);

            if (ps.executeUpdate() == 0) {

                System.out.println("No database row updated.");
                return;
            }

            MenuItem newItem = new MenuItem(
                    id, name, category, price
            );

            menu.set(menu.indexOf(oldItem), newItem);
            foodMap.put(id, newItem);

            System.out.println("Food item updated successfully!");

        } catch (SQLException e) {

            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Delete food using SQL Soft Delete
    public void deleteItem(int id) {

        MenuItem item = foodMap.get(id);

        if (item == null) {

            System.out.println("Food item not found!");
            return;
        }

        String sql = "UPDATE menu_items SET is_active=FALSE "
                + "WHERE item_id=? AND is_active=TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {

                System.out.println("No database row updated.");
                return;
            }

            menu.remove(item);
            foodMap.remove(id);
            foodIds.remove(id);

            System.out.println("Food item deleted successfully!");

        } catch (SQLException e) {

            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Sort menu using Comparator
    public void sortMenu(int choice) {

        Comparator<MenuItem> byPrice =
                Comparator.comparingDouble(MenuItem::getPrice);

        if (choice == 1) {

            Collections.sort(menu, byPrice);

        } else if (choice == 2) {

            Collections.sort(menu, byPrice.reversed());

        } else if (choice == 3) {

            Collections.sort(menu,
                    Comparator.comparing(
                            MenuItem::getItemName,
                            String.CASE_INSENSITIVE_ORDER
                    ));

        } else {

            System.out.println("Invalid sorting choice!");
            return;
        }

        displayMenu();
    }

    // Display tables
    public void displayTables() {

        System.out.println("\n========== TABLE STATUS ==========");

        for (int i = 0; i < tables.length; i++) {

            System.out.println("Table " + (i + 1) + " : " +
                    (tables[i] ? "Occupied" : "Available"));
        }
    }

    // Assign table
    public void assignTable(int id) {

        if (id < 1 || id > 10) {

            System.out.println("Invalid table number!");

        } else if (tables[id - 1]) {

            System.out.println("Table already occupied!");

        } else {

            tables[id - 1] = true;

            tableOrders.put(id, new ArrayList<>());

            System.out.println("Table assigned successfully!");
        }
    }

    // Free table
    public void freeTable(int id) {

        if (id < 1 || id > 10) {

            System.out.println("Invalid table number!");

        } else if (!tables[id - 1]) {

            System.out.println("Table is already available!");

        } else if (!tableOrders.get(id).isEmpty()) {

            System.out.println(
                    "Unpaid orders! Complete payment first."
            );

        } else {

            tableOrders.remove(id);
            tables[id - 1] = false;

            System.out.println("Table freed successfully!");
        }
    }

    // Validate occupied table
    public boolean validOccupiedTable(int id) {

        if (id < 1 || id > tables.length) {

            System.out.println("Invalid table number!");
            return false;
        }

        if (!tables[id - 1]) {

            System.out.println("Table is not occupied!");
            return false;
        }

        return true;
    }

    // Add order and send to kitchen
    public void addOrder(int tableId, int itemId, int quantity) {

        if (!validOccupiedTable(tableId)) {
            return;
        }

        MenuItem item = searchItem(itemId);

        if (item == null) {

            System.out.println("Food item not found!");

        } else if (quantity <= 0) {

            System.out.println("Invalid quantity!");

        } else {

            OrderItem order = new OrderItem(item, quantity);

            tableOrders.get(tableId).add(order);

            kitchenQueue.offer(order);

            kitchenTables.put(order, tableId);

            System.out.println("Order sent to kitchen!");
            System.out.println("Order added successfully!");
        }
    }

    // Display table-wise orders
    public void displayOrders(int tableId) {

        if (!validOccupiedTable(tableId)) {
            return;
        }

        System.out.println("\nOrders for Table " + tableId);

        for (OrderItem order : tableOrders.get(tableId)) {

            order.displayOrderItem();

            System.out.println("Status: " +
                    (kitchenTables.containsKey(order)
                            ? "Pending" : "Prepared"));
        }

        System.out.printf("Subtotal: Rs. %.2f%n",
                getOrderTotal(tableId));
    }

    // Calculate table-wise total
    public double getOrderTotal(int tableId) {

        double total = 0;

        for (OrderItem order :
                tableOrders.getOrDefault(
                        tableId, new ArrayList<>())) {

            total += order.getTotal();
        }

        return total;
    }

    // Calculate GST
    public double calculateGST(int tableId) {

        return getOrderTotal(tableId) * 0.05;
    }

    // Generate customer bill
    public boolean generateBill(int tableId) {

        if (!validOccupiedTable(tableId)) {
            return false;
        }

        if (tableOrders.get(tableId).isEmpty()) {

            System.out.println("No orders available!");
            return false;
        }

        displayOrders(tableId);

        double gst = calculateGST(tableId);

        System.out.printf("GST (5%%): Rs. %.2f%n", gst);

        System.out.printf("Final Amount: Rs. %.2f%n",
                getOrderTotal(tableId) + gst);

        return true;
    }

    // Display pending kitchen orders
    public void displayKitchenQueue() {

        if (kitchenQueue.isEmpty()) {

            System.out.println("No pending kitchen orders!");
            return;
        }

        System.out.println("\n========== KITCHEN QUEUE ==========");

        for (OrderItem order : kitchenQueue) {

            System.out.println("Table: " +
                    kitchenTables.get(order));

            order.displayOrderItem();
        }
    }

    // Prepare next order using FIFO
    public void prepareNextOrder() {

        OrderItem order = kitchenQueue.poll();

        if (order == null) {

            System.out.println("No pending kitchen orders!");
            return;
        }

        int tableId = kitchenTables.remove(order);

        System.out.println("Prepared order for Table " + tableId);

        order.displayOrderItem();
    }

    // Complete payment
    public void completePayment(int tableId) {

        if (!validOccupiedTable(tableId)) {
            return;
        }

        if (tableOrders.get(tableId).isEmpty()) {

            System.out.println("No orders available!");
            return;
        }

        for (OrderItem order : tableOrders.get(tableId)) {

            if (kitchenTables.containsKey(order)) {

                System.out.println(
                        "Food preparation pending! Complete kitchen orders first."
                );

                return;
            }
        }

        totalSales += getOrderTotal(tableId)
                + calculateGST(tableId);

        paidBills++;

        tableOrders.remove(tableId);

        tables[tableId - 1] = false;

        System.out.println(
                "Payment recorded. Table freed successfully!"
        );
    }

    // Generate restaurant reports
    public void generateReports() {

        int occupied = 0;
        int activeOrders = 0;

        for (boolean table : tables) {

            if (table) {
                occupied++;
            }
        }

        for (ArrayList<OrderItem> orders : tableOrders.values()) {

            activeOrders += orders.size();
        }

        System.out.println("\n========== RESTAURANT REPORT ==========");

        System.out.println("Total Menu Items: " + menu.size());
        System.out.println("Active Order Entries: " + activeOrders);
        System.out.println("Total Tables: " + tables.length);
        System.out.println("Occupied Tables: " + occupied);

        System.out.println("Available Tables: " +
                (tables.length - occupied));

        System.out.println("Completed Bills: " + paidBills);

        System.out.println("Pending Kitchen Orders: " +
                kitchenQueue.size());

        double pendingAmount = 0;

        for (int id : tableOrders.keySet()) {

            pendingAmount += getOrderTotal(id)
                    + calculateGST(id);
        }

        System.out.printf("Pending Amount: Rs. %.2f%n",
                pendingAmount);

        System.out.printf(
                "Total Payments (including GST): Rs. %.2f%n",
                totalSales
        );
    }
}