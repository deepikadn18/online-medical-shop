import java.util.Scanner;

public class MedicalShopApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== ONLINE MEDICAL SHOP =====");
        System.out.println("1. Human Medicines");
        System.out.println("2. Pet Medicines");
        System.out.print("Select Mode: ");
        int mode = sc.nextInt();

        String type;
        if (mode == 1) type = "HUMAN";
        else if (mode == 2) type = "PET";
        else {
            System.out.println("❌ Invalid mode selected. Exiting...");
            sc.close();
            return;
        }

        int choice;

        do {
            System.out.println("\n========= MENU =========");
            System.out.println("1. View Products");
            System.out.println("2. Add to Cart (Single/Multiple Items)");
            System.out.println("3. Cart Display");
            System.out.println("4. Checkout");
            System.out.println("5. Back to Menu");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    ProductDAO.displayProducts(type);
                    break;

                case 2: {
                    System.out.println("Add items (Enter 0 as Product ID to stop)");

                    while (true) {
                        System.out.print("Enter Product ID (0 to stop): ");
                        int pid = sc.nextInt();
                        if (pid == 0) break;

                        System.out.print("Enter Quantity: ");
                        int qty = sc.nextInt();

                        if (qty <= 0) {
                            System.out.println("❌ Quantity must be > 0");
                            continue;
                        }

                        if (!ProductDAO.isProductInType(pid, type)) {
                            System.out.println("❌ This product does not belong to " + type + " mode.");
                            continue;
                        }

                        if (ProductDAO.checkStock(pid, qty)) {
                            CartDAO.addToCart(pid, qty);
                            System.out.println("✔ Added to cart!");
                        } else {
                            System.out.println("❌ Insufficient stock!");
                        }
                    }
                    break;
                }

                case 3:
                    CartDAO.displayCartAndReturnTotal();
                    break;

                case 4: {
                    double total = CartDAO.getTotalAmount();   // ✅ total only (no cart print)

                    if (total <= 0) {
                        System.out.println("❌ Cart is empty. Add products first.");
                        break;
                    }

                    System.out.println("\nTotal Amount: ₹" + total);

                    System.out.print("Enter Coupon Code (MED10 / MED20 / PET5 / NO): ");
                    String coupon = sc.next();

                    double discount = BillCalculator.calculateDiscount(total, coupon, type);
                    double finalAmount = total - discount;

                    System.out.println("\n===== BILL =====");
                    System.out.println("Total Amount : ₹" + total);
                    System.out.println("Discount     : ₹" + discount);
                    System.out.println("Final Amount : ₹" + finalAmount);

                    OrderDAO.saveOrder(total, discount, finalAmount);
                    CartDAO.clearCart();

                    System.out.println("✔ Order placed successfully!");
                    break;
                }

                case 5:
                    System.out.println("✔ Back to Menu");
                    break;

                case 6:
                    System.out.println("Thank you for shopping!");
                    break;

                default:
                    System.out.println("❌ Invalid choice!");
            }

        } while (choice != 6);

        sc.close();
    }
}