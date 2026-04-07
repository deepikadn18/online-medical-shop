package com.medshop.legacy;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    // Add item to cart (if same product added again, update qty)
    public static void addToCart(int productId, int quantity) {

        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("Database connection failed.");
            return;
        }

        try {
            con.setAutoCommit(false);

            // Check if already in cart
            PreparedStatement check = con.prepareStatement(
                    "SELECT quantity FROM cart WHERE product_id = ?"
            );
            check.setInt(1, productId);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                PreparedStatement upd = con.prepareStatement(
                        "UPDATE cart SET quantity = quantity + ? WHERE product_id = ?"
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
                    "UPDATE medical_products SET stock = stock - ? WHERE product_id = ?"
            );
            stockUpd.setInt(1, quantity);
            stockUpd.setInt(2, productId);
            stockUpd.executeUpdate();
            stockUpd.close();

            con.commit();

        } catch (Exception e) {
            try {
                con.rollback();
            } catch (Exception ignored) {}
            e.printStackTrace();
        } finally {
            try {
                con.setAutoCommit(true);
            } catch (Exception ignored) {}
            try {
                con.close();
            } catch (Exception ignored) {}
        }
    }

    // Get total only (used in checkout)
    public static double getTotalAmount() {

        Connection con = DBConnection.getConnection();
        if (con == null) return 0;

        double total = 0;

        try {
            String sql =
                    "SELECT COALESCE(SUM(p.price * c.quantity), 0) AS total " +
                    "FROM cart c " +
                    "JOIN medical_products p ON c.product_id = p.product_id";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                total = rs.getDouble("total");
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                con.close();
            } catch (Exception ignored) {}
        }

        return total;
    }

    // Returns cart items list (used by API / UI)
    public static List<CartItem> getCartItems() {

        List<CartItem> items = new ArrayList<>();
        Connection con = DBConnection.getConnection();
        if (con == null) return items;

        try {
            String sql =
                    "SELECT p.product_id, p.product_name, p.price, c.quantity, " +
                    "(p.price * c.quantity) AS item_total " +
                    "FROM cart c " +
                    "JOIN medical_products p ON c.product_id = p.product_id";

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
            try {
                con.close();
            } catch (Exception ignored) {}
        }

        return items;
    }

    // Get existing cart medicine type (HUMAN / PET)
    public static String getCartMedicineType() {

        Connection con = DBConnection.getConnection();
        if (con == null) return null;

        String type = null;

        try {
            String sql =
                    "SELECT DISTINCT p.medicine_type " +
                    "FROM cart c " +
                    "JOIN medical_products p ON c.product_id = p.product_id " +
                    "LIMIT 1";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                type = rs.getString("medicine_type");
            }

            rs.close();
            ps.close();

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                con.close();
            } catch (Exception ignored) {}
        }

        return type;
    }

    //remove from cart
    public static void removeFromCart(int productId) {
    Connection con = DBConnection.getConnection();
    if (con == null) return;

    try {
        con.setAutoCommit(false);

        int qty = 0;

        PreparedStatement getQty = con.prepareStatement(
                "SELECT quantity FROM cart WHERE product_id = ?"
        );
        getQty.setInt(1, productId);
        ResultSet rs = getQty.executeQuery();

        if (rs.next()) {
            qty = rs.getInt("quantity");
        }

        rs.close();
        getQty.close();

        if (qty > 0) {
            PreparedStatement deleteItem = con.prepareStatement(
                    "DELETE FROM cart WHERE product_id = ?"
            );
            deleteItem.setInt(1, productId);
            deleteItem.executeUpdate();
            deleteItem.close();

            PreparedStatement restoreStock = con.prepareStatement(
                    "UPDATE medical_products SET stock = stock + ? WHERE product_id = ?"
            );
            restoreStock.setInt(1, qty);
            restoreStock.setInt(2, productId);
            restoreStock.executeUpdate();
            restoreStock.close();
        }

        con.commit();
    } catch (Exception e) {
        try { con.rollback(); } catch (Exception ignored) {}
        e.printStackTrace();
    } finally {
        try { con.setAutoCommit(true); } catch (Exception ignored) {}
        try { con.close(); } catch (Exception ignored) {}
    }
    }

    // Clear cart after checkout / manual clear
    public static void clearCart() {

        Connection con = DBConnection.getConnection();
        if (con == null) return;

        try (Statement st = con.createStatement()) {
            st.executeUpdate("DELETE FROM cart");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                con.close();
            } catch (Exception ignored) {}
        }
    }
}