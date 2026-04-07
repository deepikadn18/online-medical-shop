import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MedicalShopSwingApp extends JFrame {

    private String type = "HUMAN";

    private final DefaultTableModel productModel =
            new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Stock"}, 0);

    private final DefaultTableModel cartModel =
            new DefaultTableModel(new Object[]{"ID", "Name", "Price", "Qty", "Total"}, 0);

    private final JLabel totalLabel = new JLabel("Total: ₹0.0");
    private final JTextField qtyField = new JTextField("1", 5);
    private final JTextField couponField = new JTextField("NO", 10);

    private final JTable productTable = new JTable(productModel);
    private final JTable cartTable = new JTable(cartModel);

    public MedicalShopSwingApp() {
        setTitle("Online Medical Shop (Swing UI)");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top: Mode select
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton humanBtn = new JButton("Human");
        JButton petBtn = new JButton("Pet");

        top.add(new JLabel("Mode: "));
        top.add(humanBtn);
        top.add(petBtn);

        humanBtn.addActionListener(e -> {
            type = "HUMAN";
            loadProducts();
        });

        petBtn.addActionListener(e -> {
            type = "PET";
            loadProducts();
        });

        // Center: split products & cart
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.55);

        // Products panel
        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Products (" + type + ")"));
        left.add(new JScrollPane(productTable), BorderLayout.CENTER);

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("Add to Cart");
        addPanel.add(new JLabel("Qty:"));
        addPanel.add(qtyField);
        addPanel.add(addBtn);
        left.add(addPanel, BorderLayout.SOUTH);

        // Cart panel
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Cart"));
        right.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel checkoutPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshCartBtn = new JButton("Refresh Cart");
        JButton checkoutBtn = new JButton("Checkout");
        JButton clearBtn = new JButton("Clear Cart");

        checkoutPanel.add(totalLabel);
        checkoutPanel.add(new JLabel("Coupon:"));
        checkoutPanel.add(couponField);
        checkoutPanel.add(checkoutBtn);
        checkoutPanel.add(refreshCartBtn);
        checkoutPanel.add(clearBtn);

        right.add(checkoutPanel, BorderLayout.SOUTH);

        split.setLeftComponent(left);
        split.setRightComponent(right);

        // Actions
        addBtn.addActionListener(e -> addSelectedProductToCart());
        refreshCartBtn.addActionListener(e -> loadCart());
        clearBtn.addActionListener(e -> {
            CartDAO.clearCart();
            loadCart();
            JOptionPane.showMessageDialog(this, "Cart cleared.");
        });

        checkoutBtn.addActionListener(e -> checkout());

        // Layout
        add(top, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        loadProducts();
        loadCart();
    }

    private void loadProducts() {
        // update title border
        ((javax.swing.border.TitledBorder)((JPanel)((JSplitPane)getContentPane().getComponent(1)).getLeftComponent()).getBorder())
                .setTitle("Products (" + type + ")");
        repaint();

        productModel.setRowCount(0);
        List<Product> products = ProductDAO.getProductsByType(type);

        for (Product p : products) {
            productModel.addRow(new Object[]{p.id, p.name, p.price, p.stock});
        }
    }

    private void loadCart() {
        cartModel.setRowCount(0);
        List<CartItem> items = CartDAO.getCartItems();

        double total = 0;
        for (CartItem c : items) {
            cartModel.addRow(new Object[]{c.id, c.name, c.price, c.qty, c.total});
            total += c.total;
        }
        totalLabel.setText("Total: ₹" + total);
    }

    private void addSelectedProductToCart() {
        int row = productTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first.");
            return;
        }

        int pid = (int) productModel.getValueAt(row, 0);

        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
            return;
        }

        if (qty <= 0) {
            JOptionPane.showMessageDialog(this, "Quantity must be > 0.");
            return;
        }

        if (!ProductDAO.isProductInType(pid, type)) {
            JOptionPane.showMessageDialog(this, "This product is not in " + type + " mode.");
            return;
        }

        if (!ProductDAO.checkStock(pid, qty)) {
            JOptionPane.showMessageDialog(this, "Insufficient stock.");
            return;
        }

        CartDAO.addToCart(pid, qty);
        loadProducts(); // stock reduced
        loadCart();
        JOptionPane.showMessageDialog(this, "Added to cart!");
    }

    private void checkout() {
        double total = CartDAO.getTotalAmount();
        if (total <= 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty.");
            return;
        }

        String coupon = couponField.getText().trim();
        double discount = BillCalculator.calculateDiscount(total, coupon, type);
        double finalAmount = total - discount;

        String bill = "Total: ₹" + total +
                      "\nDiscount: ₹" + discount +
                      "\nFinal Amount: ₹" + finalAmount;

        int confirm = JOptionPane.showConfirmDialog(this, bill + "\n\nConfirm Order?", "Checkout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            OrderDAO.saveOrder(total, discount, finalAmount);
            CartDAO.clearCart();
            loadCart();
            JOptionPane.showMessageDialog(this, "Order placed successfully!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MedicalShopSwingApp().setVisible(true));
    }
}