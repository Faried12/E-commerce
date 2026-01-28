package com.example.mycart.models;

public class Product {
    private final String id;
    private final String name;
    private final String description;
    private final String price;
    private final String oldPrice;
    private final String imageUrl;
    private final String category;

    // Tambahan field untuk keranjang
    private int quantity = 1; // default minimal 1

    public Product(String id, String name, String description, String price,
                   String oldPrice, String imageUrl, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.oldPrice = oldPrice;
        this.imageUrl = imageUrl;
        this.category = category;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPrice() { return price; }
    public String getOldPrice() { return oldPrice; }
    public String getImageUrl() { return imageUrl; }
    public String getCategory() { return category; }

    // Getter & Setter untuk quantity
    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity < 1) {
            this.quantity = 1; // biar tidak bisa < 1
        } else {
            this.quantity = quantity;
        }
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price='" + price + '\'' +
                ", oldPrice='" + oldPrice + '\'' +
                ", quantity=" + quantity +
                '}';
    }
}
