import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class CartDAO {

    // Add item to cart (if same product added again, update qty)
    public static void addToCart(int productId, int quantity) {

        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("❌ Database connection failed.");
            return;
        }

        try {
            con.setAutoCommit(false);

            // Check if already in cart
            PreparedStatement check = con.prepareStatement(
                "SELECT quantity FROM cart WHERE product_id=?"
            );
            check.setInt(1, productId);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                PreparedStatement upd = con.prepareStatement(
                    "UPDATE cart SET quantity = quantity + ? WHERE product_id=?"
                );
                upd.setInt(1, quantity);
                upd.setInt(2, productId);
                upd.executeUpdate();
                upd.close();
            } else {
                PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO cart(product_id, quantity) VALUES (?, ?)"
                );
                ins.setInt(1, productId);
                ins.setInt(2, quantity);
                ins.executeUpdate();
                ins.close();
            }

            rs.close();
            check.close();

            // Reduce stock
            PreparedStatement stockUpd = con.prepareStatement(
                "UPDATE medical_products SET stock = stock - ? WHERE product_id=?"
            );
            stockUpd.setInt(1, quantity);
            stockUpd.setInt(2, productId);
            stockUpd.executeUpdate();
            stockUpd.close();

            con.commit();

        } catch (Exception e) {
            try { con.rollback(); } catch (Exception ignored) {}
            e.printStackTrace();
        } finally {
            try { con.setAutoCommit(true); } catch (Exception ignored) {}
            try { con.close(); } catch (Exception ignored) {}
        }
    }


    // Display cart and return total (prints cart)
    public static double displayCartAndReturnTotal() {

        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("❌ Database connection failed.");
            return 0;
        }

        double grandTotal = 0;

        try {
            String sql =
                "SELECT p.product_id, p.product_name, p.price, c.quantity, (p.price*c.quantity) AS item_total " +
                "FROM cart c JOIN medical_products p ON c.product_id = p.product_id";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            System.out.println("\n------ YOUR CART ------");
            System.out.println("--------------------------------------------------------------");
            System.out.println("ID | Name | Price | Qty | Total");
            System.out.println("--------------------------------------------------------------");

            boolean empty = true;

            while (rs.next()) {
                empty = false;

                int id = rs.getInt("product_id");
                String name = rs.getString("product_name");
                double price = rs.getDouble("price");
                int qty = rs.getInt("quantity");
                double itemTotal = rs.getDouble("item_total");

                grandTotal += itemTotal;

                System.out.println(id + " | " + name + " | ₹" + price + " | " + qty + " | ₹" + itemTotal);
            }

            if (empty) {
                System.out.println("Cart is empty.");
            }

            System.out.println("--------------------------------------------------------------");
            System.out.println("Grand Total: ₹" + grandTotal);

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }

        return grandTotal;
    }


    // ✅ Get total only (NO printing) - used in checkout
    public static double getTotalAmount() {

        Connection con = DBConnection.getConnection();
        if (con == null) return 0;

        double total = 0;

        try {
            String sql =
                "SELECT COALESCE(SUM(p.price * c.quantity), 0) AS total " +
                "FROM cart c JOIN medical_products p ON c.product_id = p.product_id";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) total = rs.getDouble("total");

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }

        return total;
    }


    // ✅ Used for Swing UI (returns cart items list)
    public static List<CartItem> getCartItems() {

        List<CartItem> items = new ArrayList<>();
        Connection con = DBConnection.getConnection();
        if (con == null) return items;

        try {
            String sql =
                "SELECT p.product_id, p.product_name, p.price, c.quantity, (p.price*c.quantity) AS item_total " +
                "FROM cart c JOIN medical_products p ON c.product_id = p.product_id";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                items.add(new CartItem(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity"),
                    rs.getDouble("item_total")
                ));
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }

        return items;
    }


    // Clear cart after checkout
    public static void clearCart() {

        Connection con = DBConnection.getConnection();
        if (con == null) return;

        try (Statement st = con.createStatement()) {
            st.executeUpdate("DELETE FROM cart");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }
    }
}