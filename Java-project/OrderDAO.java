import java.sql.*;

public class OrderDAO {

    public static void saveOrder(double total, double discount, double finalAmount) {

        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("❌ Database connection failed.");
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO orders(total_amount, discount, final_amount) VALUES (?, ?, ?)")) {

            ps.setDouble(1, total);
            ps.setDouble(2, discount);
            ps.setDouble(3, finalAmount);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }
    }
}