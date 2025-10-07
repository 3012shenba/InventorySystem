import java.sql.*;
import java.util.*;

public class inventorySystem {

    // Database connection details
    static final String URL = "jdbc:mysql://localhost:3306/inventory_db?useSSL=false&serverTimezone=UTC";
    static final String USER = "root";
    static final String PASS = "2004";

    static Connection con;

    public static void connectDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");  // Load MySQL JDBC driver
            con = DriverManager.getConnection(URL, USER, PASS);
            System.out.println(" Database Connected Successfully!");
        } catch (Exception e) {
            System.out.println(" Connection Failed: " + e.getMessage());
        }
    }

    public static void addProduct() {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter product name: ");
            String name = sc.nextLine();
            System.out.print("Enter quantity: ");
            int quantity = sc.nextInt();
            System.out.print("Enter price: ");
            double price = sc.nextDouble();

            String sql = "INSERT INTO products(name, quantity, price) VALUES(?,?,?)";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, name);
            pst.setInt(2, quantity);
            pst.setDouble(3, price);
            pst.executeUpdate();

            System.out.println(" Product Added Successfully!");
        } catch (Exception e) {
            System.out.println(" Error Adding Product: " + e.getMessage());
        }
    }

    public static void viewProducts() {
        try {
            String sql = "SELECT * FROM products";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n=== Product List ===");
            System.out.printf("%-5s %-20s %-10s %-10s\n", "ID", "Name", "Qty", "Price");
            System.out.println("-------------------------------------------");

            while (rs.next()) {
                System.out.printf("%-5d %-20s %-10d %-10.2f\n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"));
            }
        } catch (Exception e) {
            System.out.println(" Error Viewing Products: " + e.getMessage());
        }
    }

    public static void updateProduct() {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter product ID to update: ");
            int id = sc.nextInt();
            System.out.print("Enter new quantity: ");
            int quantity = sc.nextInt();
            System.out.print("Enter new price: ");
            double price = sc.nextDouble();

            String sql = "UPDATE products SET quantity=?, price=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, quantity);
            pst.setDouble(2, price);
            pst.setInt(3, id);
            int rows = pst.executeUpdate();

            if (rows > 0)
                System.out.println(" Product Updated Successfully!");
            else
                System.out.println(" Product ID not found.");
        } catch (Exception e) {
            System.out.println(" Error Updating Product: " + e.getMessage());
        }
    }

    public static void deleteProduct() {
        try {
            Scanner sc = new Scanner(System.in);
            System.out.print("Enter product ID to delete: ");
            int id = sc.nextInt();

            String sql = "DELETE FROM products WHERE id=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setInt(1, id);
            int rows = pst.executeUpdate();

            if (rows > 0)
                System.out.println(" Product Deleted Successfully!");
            else
                System.out.println(" Product ID not found.");
        } catch (Exception e) {
            System.out.println(" Error Deleting Product: " + e.getMessage());
        }
    }

    public static void generateReport() {
        try {
            String sql = "SELECT COUNT(*) AS totalProducts, SUM(quantity) AS totalQuantity, SUM(quantity*price) AS totalValue FROM products";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            if (rs.next()) {
                System.out.println("\n=== Inventory Report ===");
                System.out.println("Total Products      : " + rs.getInt("totalProducts"));
                System.out.println("Total Quantity      : " + rs.getInt("totalQuantity"));
                System.out.println("Total Stock Value   : ₹" + rs.getDouble("totalValue"));
            }
        } catch (Exception e) {
            System.out.println(" Error Generating Report: " + e.getMessage());
        }
    }

    //  Main Menu
    public static void main(String[] args) {
        connectDB();
        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n===== Inventory Menu =====");
            System.out.println("1 Add Product");
            System.out.println("2 View Products");
            System.out.println("3 Update Product");
            System.out.println("4 Delete Product");
            System.out.println("5 Generate Report");
            System.out.println("6 Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1 -> addProduct();
                case 2 -> viewProducts();
                case 3 -> updateProduct();
                case 4 -> deleteProduct();
                case 5 -> generateReport();
                case 6 -> System.out.println(" Exiting... Bye!");
                default -> System.out.println(" Invalid choice, try again!");
            }
        } while (choice != 6);

        try {
            con.close();
        } catch (Exception e) {
            System.out.println("Error closing connection!");
        }
    }
}
