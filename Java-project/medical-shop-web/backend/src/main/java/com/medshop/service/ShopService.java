package com.medshop.service;

import com.medshop.legacy.BillCalculator;
import com.medshop.legacy.CartDAO;
import com.medshop.legacy.CartItem;
import com.medshop.legacy.OrderDAO;
import com.medshop.legacy.Product;
import com.medshop.legacy.ProductDAO;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShopService {

    public List<Product> getProducts(String type) {
        return ProductDAO.getProductsByType(type);
    }

    public List<CartItem> getCartItems() {
        return CartDAO.getCartItems();
    }

    public List<Map<String, Object>> getOrders() {
        return OrderDAO.getOrders();
    }

    public List<Map<String, Object>> getOrderItems(int orderId) {
        return OrderDAO.getOrderItems(orderId);
    }

    public Map<String, Object> addToCart(int productId, int quantity, String type) {
        Map<String, Object> res = new HashMap<>();

        if (quantity <= 0) {
            res.put("ok", false);
            res.put("msg", "Quantity must be > 0");
            return res;
        }

        if (!ProductDAO.isProductInType(productId, type)) {
            res.put("ok", false);
            res.put("msg", "This product does not belong to " + type + " mode.");
            return res;
        }

        String existingCartType = CartDAO.getCartMedicineType();
        if (existingCartType != null && !existingCartType.equalsIgnoreCase(type)) {
            res.put("ok", false);
            res.put("msg", "Cart already contains " + existingCartType +
                    " medicines. Clear cart before adding " + type + " items.");
            return res;
        }

        if (!ProductDAO.checkStock(productId, quantity)) {
            res.put("ok", false);
            res.put("msg", "Insufficient stock!");
            return res;
        }

        CartDAO.addToCart(productId, quantity);
        res.put("ok", true);
        res.put("msg", "Added to cart!");
        return res;
    }

    public Map<String, Object> clearCart() {
        CartDAO.clearCart();
        return Map.of("ok", true, "msg", "Cart cleared");
    }

    public Map<String, Object> checkout(String type, String coupon) {
        double total = CartDAO.getTotalAmount();
        if (total <= 0) {
            return Map.of("ok", false, "msg", "Cart is empty. Add items first.");
        }

        List<CartItem> cartItems = CartDAO.getCartItems();

        double discount = BillCalculator.calculateDiscount(total, coupon, type);
        double finalAmount = total - discount;

        int orderId = OrderDAO.saveOrder(total, discount, finalAmount, cartItems);
        CartDAO.clearCart();

        return Map.of(
                "ok", true,
                "orderId", orderId,
                "total", total,
                "discount", discount,
                "finalAmount", finalAmount,
                "msg", "Order placed successfully!"
        );
    }
}