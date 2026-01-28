package com.example.mycart.models;

import androidx.annotation.Nullable;

/**
 * Model untuk item di keranjang.
 * Memiliki referensi ke Product (seluruh data produk) dan quantity.
 * Sekarang juga menyimpan cartId (id row di tabel cart) untuk update/hapus.
 */
public class CartItem {

    private int cartId;          // id row di tabel cart
    private Product product;
    private int quantity;

    // Konstruktor baru dengan cartId
    public CartItem(int cartId, Product product, int quantity) {
        this.cartId = cartId;
        this.product = product;
        this.quantity = quantity;
    }

    // Konstruktor lama (cartId default -1 jika belum tersimpan di server)
    public CartItem(Product product, int quantity) {
        this(-1, product, quantity);
    }

    // --- getters / setters ---
    public int getCartId() {
        return cartId;
    }

    public void setCartId(int cartId) {
        this.cartId = cartId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) { this.product = product; }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) { this.quantity = quantity; }

    /**
     * Helper: konversi harga produk (string) ke double
     * Gunakan ini jika Price di Product disimpan sebagai String.
     */
    public double getProductPriceDouble() {
        try {
            return Double.parseDouble(product.getPrice());
        } catch (Exception e) {
            return 0.0;
        }
    }

    // Optional: Equals dan hashCode berdasarkan cartId untuk memudahkan remove/update di list
    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CartItem)) return false;
        CartItem other = (CartItem) obj;
        return this.cartId == other.cartId;
    }

    @Override
    public int hashCode() {
        return cartId;
    }
}
