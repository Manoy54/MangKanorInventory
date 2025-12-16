
public class Product {
    private String productId;
    private String name;
    private double price;
    private int quantity;
    private String category;
    private String type;

    public Product(String productId, String name, double price, int quantity, String category, String type) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
        this.type = type;
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getCategory() {
        return category;
    }

    public String getType() {
        return type;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return String.format("%s,%s,%.2f,%d,%s,%s", productId, name, price, quantity, category, type);
    }
}
