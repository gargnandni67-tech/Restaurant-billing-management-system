import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);
    static RestaurantManager manager;

    public static void main(String[] args) {

        // NEW: Database startup
        try {

            manager = new RestaurantManager();

        } catch (java.sql.SQLException e) {

            System.out.println(
                    "Database startup failed: " + e.getMessage()
            );

            return;
        }

        int choice;

        do {
            System.out.println("\n========================================");
            System.out.println("       RESTAURANT MANAGEMENT SYSTEM");
            System.out.println("========================================");
            System.out.println("1. Menu Management");
            System.out.println("2. Table Assignment");
            System.out.println("3. Order Management");
            System.out.println("4. Billing");
            System.out.println("5. Reports");
            System.out.println("6. Kitchen Management");
            System.out.println("7. Exit");
            System.out.println("========================================");

            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    menuManagement();
                    break;

                case 2:
                    tableManagement();
                    break;

                case 3:
                    orderManagement();
                    break;

                case 4:
                    billing();
                    break;

                case 5:
                    manager.generateReports();
                    break;

                case 6:
                    kitchenManagement();
                    break;

                case 7:
                    System.out.println("Thank you for visiting!");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);

        sc.close();
    }

    // Menu Management
    public static void menuManagement() {

        int choice;

        do {
            System.out.println("\n========== MENU MANAGEMENT ==========");
            System.out.println("1. Add Food Item");
            System.out.println("2. Display Menu");
            System.out.println("3. Search Food Item");
            System.out.println("4. Update Food Item");
            System.out.println("5. Delete Food Item");
            System.out.println("6. Sort Menu");
            System.out.println("7. Back");

            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {

                case 1:

                    System.out.print("Enter Item ID: ");
                    int id = readInt();

                    System.out.print("Enter Item Name: ");
                    String name = sc.nextLine();

                    System.out.print("Enter Category: ");
                    String category = sc.nextLine();

                    System.out.print("Enter Price: ");
                    double price = readDouble();

                    manager.addItem(
                            new MenuItem(id, name, category, price)
                    );

                    break;

                case 2:

                    manager.displayMenu();
                    break;

                case 3:

                    System.out.print("Enter Item ID: ");
                    int searchId = readInt();

                    MenuItem item = manager.searchItem(searchId);

                    if (item != null) {

                        item.displayItem();

                    } else {

                        System.out.println("Item not found!");
                    }

                    break;

                case 4:

                    System.out.print("Enter Item ID to update: ");
                    int updateId = readInt();

                    if (manager.searchItem(updateId) == null) {

                        System.out.println("Food item not found!");
                        break;
                    }

                    System.out.print("Enter New Name: ");
                    String newName = sc.nextLine();

                    System.out.print("Enter New Category: ");
                    String newCategory = sc.nextLine();

                    System.out.print("Enter New Price: ");
                    double newPrice = readDouble();

                    manager.updateItem(
                            updateId, newName,
                            newCategory, newPrice
                    );

                    break;

                case 5:

                    System.out.print("Enter Item ID to delete: ");

                    manager.deleteItem(readInt());

                    break;

                case 6:

                    System.out.println("1. Price: Low to High");
                    System.out.println("2. Price: High to Low");
                    System.out.println("3. Name: A to Z");

                    System.out.print("Enter sorting choice: ");

                    manager.sortMenu(readInt());

                    break;

                case 7:
                    break;

                default:

                    System.out.println("Invalid choice!");
            }

        } while (choice != 7);
    }

    // Table Management
    public static void tableManagement() {

        int choice;

        do {
            System.out.println("\n========== TABLE ASSIGNMENT ==========");
            System.out.println("1. View Tables");
            System.out.println("2. Assign Table");
            System.out.println("3. Free Table");
            System.out.println("4. Back");

            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {

                case 1:

                    manager.displayTables();
                    break;

                case 2:

                    System.out.print("Enter Table Number (1-10): ");
                    int tableId = readInt();

                    manager.assignTable(tableId);

                    break;

                case 3:

                    System.out.print("Enter Table Number: ");
                    int freeId = readInt();

                    manager.freeTable(freeId);

                    break;

                case 4:
                    break;

                default:

                    System.out.println("Invalid choice!");
            }

        } while (choice != 4);
    }

    // Order Management
    public static void orderManagement() {

        int choice;

        do {
            System.out.println("\n========== ORDER MANAGEMENT ==========");
            System.out.println("1. Display Menu");
            System.out.println("2. Add Order");
            System.out.println("3. View Orders");
            System.out.println("4. Back");

            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {

                case 1:

                    manager.displayMenu();
                    break;

                case 2:

                    System.out.print("Enter Table Number: ");
                    int orderTable = readInt();

                    if (!manager.validOccupiedTable(orderTable)) {
                        break;
                    }

                    System.out.print("Enter Food Item ID: ");
                    int itemId = readInt();

                    System.out.print("Enter Quantity: ");
                    int quantity = readInt();

                    manager.addOrder(
                            orderTable, itemId, quantity
                    );

                    break;

                case 3:

                    System.out.print("Enter Table Number: ");

                    manager.displayOrders(readInt());

                    break;

                case 4:
                    break;

                default:

                    System.out.println("Invalid choice!");
            }

        } while (choice != 4);
    }

    // Kitchen Management
    public static void kitchenManagement() {

        int choice;

        do {
            System.out.println("\n========== KITCHEN MANAGEMENT ==========");
            System.out.println("1. View Pending Orders");
            System.out.println("2. Prepare Next Order");
            System.out.println("3. Back");

            System.out.print("Enter choice: ");

            choice = readInt();

            switch (choice) {

                case 1:

                    manager.displayKitchenQueue();
                    break;

                case 2:

                    manager.prepareNextOrder();
                    break;

                case 3:
                    break;

                default:

                    System.out.println("Invalid choice!");
            }

        } while (choice != 3);
    }

    // Billing Management
    public static void billing() {

        System.out.print("Enter Table Number: ");
        int tableId = readInt();

        if (manager.generateBill(tableId)) {

            System.out.print(
                    "Confirm payment (1 = Yes, 2 = No): "
            );

            if (readInt() == 1) {

                manager.completePayment(tableId);

            } else {

                System.out.println("Payment pending.");
            }
        }
    }

    // Exception handling for integer input
    public static int readInt() {

        while (true) {

            try {

                return Integer.parseInt(sc.nextLine().trim());

            } catch (NumberFormatException e) {

                System.out.print("Enter a valid number: ");
            }
        }
    }

    // Exception handling for price input
    public static double readDouble() {

        while (true) {

            try {

                double value =
                        Double.parseDouble(sc.nextLine().trim());

                if (Double.isFinite(value) && value > 0) {

                    return value;
                }

                System.out.print("Enter a positive price: ");

            } catch (NumberFormatException e) {

                System.out.print("Enter a valid price: ");
            }
        }
    }
}