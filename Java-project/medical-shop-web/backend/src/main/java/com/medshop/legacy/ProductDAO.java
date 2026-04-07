package com.medshop.legacy;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ProductDAO {

    // Display products by type (HUMAN / PET) - console output
    public static void displayProducts(String type) {

        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        String sql = "SELECT product_id, product_name, price, stock " +
                     "FROM medical_products WHERE medicine_type=? ORDER BY product_id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type);

            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n---- Available " + type + " Medicines ----");
                System.out.println("------------------------------------------------");
                System.out.println("ID | Name | Price | Stock");
                System.out.println("------------------------------------------------");

                boolean found = false;

                while (rs.next()) {
                    found = true;
                    System.out.println(
                        rs.getInt("product_id") + " | " +
                        rs.getString("product_name") + " | ₹" +
                        rs.getDouble("price") + " | " +
                        rs.getInt("stock")
                    );
                }

                if (!found) System.out.println("No products found for type: " + type);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }
    }


    // ✅ For Swing: return product list instead of printing
    public static List<Product> getProductsByType(String type) {

        List<Product> list = new ArrayList<>();
        Connection con = DBConnection.getConnection();
        if (con == null) return list;

        String sql = "SELECT product_id, product_name, price, stock " +
                     "FROM medical_products WHERE medicine_type=? ORDER BY product_id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, type);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("product_name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }

        return list;
    }


    // Check if product belongs to selected mode (HUMAN / PET)
    public static boolean isProductInType(int productId, String type) {

        Connection con = DBConnection.getConnection();
        if (con == null) return false;

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT 1 FROM medical_products WHERE product_id=? AND medicine_type=?")) {

            ps.setInt(1, productId);
            ps.setString(2, type);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }
    }


    // Check stock before adding to cart
    public static boolean checkStock(int productId, int quantity) {

        Connection con = DBConnection.getConnection();
        if (con == null) return false;

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT stock FROM medical_products WHERE product_id=?")) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("stock") >= quantity;
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try { con.close(); } catch (Exception ignored) {}
        }

        return false;
    }
}