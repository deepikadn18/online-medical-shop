package com.medshop.api;

import com.medshop.legacy.CartDAO;
import com.medshop.legacy.CartItem;
import com.medshop.legacy.Product;
import com.medshop.service.ShopService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    @GetMapping("/products")
    public List<Product> products(@RequestParam("type") String type) {
        return shopService.getProducts(type);
    }

    @GetMapping("/orders")
    public List<Map<String, Object>> orders() {
        return shopService.getOrders();
    }

    @GetMapping("/orders/{orderId}/items")
    public List<Map<String, Object>> orderItems(@PathVariable int orderId) {
        return shopService.getOrderItems(orderId);
    }

    @GetMapping("/cart")
    public List<CartItem> cart() {
        return shopService.getCartItems();
    }

    @PostMapping("/cart/add")
    public Map<String, Object> addToCart(@RequestBody Map<String, Object> body) {
        Object pidObj = body.get("productId");
        Object qtyObj = body.get("quantity");

        if (pidObj == null || qtyObj == null) {
            return Map.of("ok", false, "msg", "Missing productId or quantity");
        }

        int productId = ((Number) pidObj).intValue();
        int quantity = ((Number) qtyObj).intValue();
        String type = String.valueOf(body.get("type"));

        return shopService.addToCart(productId, quantity, type);
    }

    @PostMapping("/cart/clear")
    public Map<String, Object> clearCart() {
        return shopService.clearCart();
    }

    @PostMapping("/checkout")
    public Map<String, Object> checkout(@RequestBody Map<String, String> body) {
        String type = body.getOrDefault("type", "HUMAN");
        String coupon = body.getOrDefault("coupon", "NO");
        return shopService.checkout(type, coupon);
    }
    @PostMapping("/cart/remove")
    public Map<String, Object> removeFromCart(@RequestBody Map<String, Object> body) {
    Object pidObj = body.get("productId");

    if (pidObj == null) {
        return Map.of("ok", false, "msg", "Missing productId");
    }

    int productId = ((Number) pidObj).intValue();
    CartDAO.removeFromCart(productId);

    return Map.of("ok", true, "msg", "Item removed from cart");
    }
}