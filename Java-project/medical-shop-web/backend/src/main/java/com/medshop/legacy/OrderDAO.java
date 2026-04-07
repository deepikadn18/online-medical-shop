package com.medshop.legacy;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrderDAO {

    public static int saveOrder(double total, double discount, double finalAmount, List<CartItem> cartItems) {
        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("Database connection failed.");
            return -1;
        }

        int orderId = -1;

        try {
            con.setAutoCommit(false);

            String orderSql = "INSERT INTO orders(total_amount, discount, final_amount) VALUES (?, ?, ?)";
            PreparedStatement orderPs = con.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);

            orderPs.setDouble(1, total);
            orderPs.setDouble(2, discount);
            orderPs.setDouble(3, finalAmount);
            orderPs.executeUpdate();

            ResultSet keys = orderPs.getGeneratedKeys();
            if (keys.next()) {
                orderId = keys.getInt(1);
            }

            keys.close();
            orderPs.close();

            String itemSql = "INSERT INTO order_items(order_id, product_id, product_name, price, quantity, item_total) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement itemPs = con.prepareStatement(itemSql);

            for (CartItem item : cartItems) {
                itemPs.setInt(1, orderId);
                itemPs.setInt(2, item.getProductId());
                itemPs.setString(3, item.getProductName());
                itemPs.setDouble(4, item.getPrice());
                itemPs.setInt(5, item.getQuantity());
                itemPs.setDouble(6, item.getItemTotal());
                itemPs.addBatch();
            }

            itemPs.executeBatch();
            itemPs.close();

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

        return orderId;
    }

    public static List<Map<String, Object>> getOrders() {
        List<Map<String, Object>> orders = new ArrayList<>();

        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("Database connection failed.");
            return orders;
        }

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT order_id, total_amount, discount, final_amount, order_date FROM orders ORDER BY order_id DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("orderId", rs.getInt("order_id"));
                row.put("totalAmount", rs.getDouble("total_amount"));
                row.put("discount", rs.getDouble("discount"));
                row.put("finalAmount", rs.getDouble("final_amount"));
                row.put("orderDate", rs.getString("order_date"));
                orders.add(row);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                con.close();
            } catch (Exception ignored) {}
        }

        return orders;
    }

    public static List<Map<String, Object>> getOrderItems(int orderId) {
        List<Map<String, Object>> items = new ArrayList<>();

        Connection con = DBConnection.getConnection();
        if (con == null) {
            System.out.println("Database connection failed.");
            return items;
        }

        try {
            String sql = "SELECT product_id, product_name, price, quantity, item_total " +
                         "FROM order_items WHERE order_id = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, orderId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("productId", rs.getInt("product_id"));
                row.put("productName", rs.getString("product_name"));
                row.put("price", rs.getDouble("price"));
                row.put("quantity", rs.getInt("quantity"));
                row.put("itemTotal", rs.getDouble("item_total"));
                items.add(row);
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
}