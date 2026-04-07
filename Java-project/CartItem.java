public class CartItem {
    public int id;
    public String name;
    public double price;
    public int qty;
    public double total;

    public CartItem(int id, String name, double price, int qty, double total) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.qty = qty;
        this.total = total;
    }
}